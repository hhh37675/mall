package com.hhh.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hhh.mall.entity.*;
import com.hhh.mall.mapper.*;
import com.hhh.mall.service.OrderService;
import com.hhh.mall.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 订单服务实现类
 * 提供订单的创建、删除等功能，支持事务管理与 Redis 分布式锁防超卖
 */
@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Autowired private CartMapper cartMapper;
    @Autowired private ProductMapper productMapper;
    @Autowired private OrderItemMapper orderItemMapper;
    @Autowired private AddressMapper addressMapper;
    @Autowired private ShopMapper shopMapper;
    @Autowired private UserService userService;

    @Autowired private RedisTemplate<String, Object> redisTemplate; // 注入 Redis

    /**
     * 创建订单 (加入分布式锁防超卖机制)
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createOrder(Long userId, Long addressId) {
        // 1. 获取购物车数据
        QueryWrapper<Cart> cartQuery = new QueryWrapper<>();
        cartQuery.eq("user_id", userId);
        List<Cart> cartList = cartMapper.selectList(cartQuery);

        if (cartList.isEmpty()) {
            throw new RuntimeException("购物车为空，无法下单");
        }

        // 2. 校验地址
        Address address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new RuntimeException("非法操作：收货地址不存在或无权使用！");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        String orderNo = UUID.randomUUID().toString().replace("-", "");
        List<OrderItem> orderItems = new ArrayList<>(); // 用于暂存订单项，优化数据库交互

        // 3. 遍历购物车，加分布式锁、扣减库存
        for (Cart cart : cartList) {
            // 定义该商品的分布式锁 Key
            String lockKey = "mall:lock:product:" + cart.getProductId();
            // 生成一个随机 UUID 作为锁的 Value，防止误删其他线程的锁
            String lockValue = UUID.randomUUID().toString();

            // 尝试获取分布式锁 (SETNX)，设置 10 秒过期时间防止死锁
            Boolean isLocked = redisTemplate.opsForValue().setIfAbsent(lockKey, lockValue, 10, TimeUnit.SECONDS);

            if (Boolean.FALSE.equals(isLocked)) {
                // 获取锁失败，说明有其他人在买这件商品，为了保护系统，直接快速失败（限流降级）
                throw new RuntimeException("当前购买人数过多，系统繁忙，请稍后再试！");
            }

            try {
                // 获取到锁，开始安全的业务操作
                Product product = productMapper.selectById(cart.getProductId());
                if (product == null) {
                    throw new RuntimeException("购物车包含已下架商品，请清理后下单！");
                }

                // 再次严格校验库存
                if (product.getStock() < cart.getQuantity()) {
                    throw new RuntimeException("商品 [" + product.getName() + "] 库存不足，仅剩 " + product.getStock() + " 件");
                }

                // 扣减库存并更新
                product.setStock(product.getStock() - cart.getQuantity());
                productMapper.updateById(product);

                redisTemplate.delete("mall:product:" + product.getId());

                // 累计订单总金额
                BigDecimal itemTotal = product.getPrice().multiply(new BigDecimal(cart.getQuantity()));
                totalAmount = totalAmount.add(itemTotal);

                // 构建订单详情项（先放在 List 里暂存）
                OrderItem item = new OrderItem();
                item.setProductId(product.getId());
                item.setProductName(product.getName());
                item.setImgUrl(product.getImgUrl());
                item.setPrice(product.getPrice());
                item.setQuantity(cart.getQuantity());
                item.setShopId(product.getShopId());
                orderItems.add(item);

            } finally {
                // 无论业务执行成功还是抛出异常，必须释放锁
                // 释放前先判断是不是自己加的锁（对比 UUID），防止因为业务执行时间过长，锁自动过期后，误删了别人的锁
                Object currentLockVal = redisTemplate.opsForValue().get(lockKey);
                if (lockValue.equals(currentLockVal)) {
                    redisTemplate.delete(lockKey);
                }
            }
        }

        // 4. 保存主订单
        Order order = new Order();
        order.setUserId(userId);
        order.setOrderNo(orderNo);
        order.setStatus(0);
        order.setReceiverName(address.getName());
        order.setReceiverPhone(address.getPhone());
        order.setAddress(address.getDetail());
        order.setTotalAmount(totalAmount);
        this.save(order); // 保存

        // 5. 批量保存订单详情
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId()); // 设置关联的主订单 ID
            orderItemMapper.insert(item);
        }

        // 6. 清空购物车
        cartMapper.delete(cartQuery);

        String cartRedisKey = "mall:cart:" + userId;
        redisTemplate.delete(cartRedisKey);

        return orderNo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrder(Long orderId) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        QueryWrapper<OrderItem> itemQuery = new QueryWrapper<>();
        itemQuery.eq("order_id", orderId);
        orderItemMapper.delete(itemQuery);

        this.removeById(orderId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handlePaySuccess(String outTradeNo, String totalAmountStr) {

        // 1. 处理充值逻辑
        if (outTradeNo.startsWith("RECHARGE_")) {
            Long userId = Long.parseLong(outTradeNo.split("_")[1]);
            BigDecimal totalAmount = new BigDecimal(totalAmountStr);

            UpdateWrapper<User> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("id", userId)
                    .setSql("balance = IFNULL(balance, 0) + " + totalAmount);
            // 传入一个空实体，防止 MyBatis-Plus 自动填充插件报空指针
            userService.update(new User(), updateWrapper);
            return;
        }

        // 2. 处理商品购买逻辑
        QueryWrapper<Order> query = new QueryWrapper<>();
        query.eq("order_no", outTradeNo);
        Order order = this.getOne(query);

        if (order != null && order.getStatus() == 0) {
            // 先修改订单状态为已支付
            order.setStatus(1);
            this.updateById(order);

            QueryWrapper<OrderItem> itemQuery = new QueryWrapper<>();
            itemQuery.eq("order_id", order.getId());
            List<OrderItem> orderItems = orderItemMapper.selectList(itemQuery);

            // 🌟 核心优化 1：使用 TreeMap 替代 HashMap。
            // TreeMap 会自动根据 Key(商家ID) 进行升序排序。
            // 这样无论多少笔并发订单，更新 user 表的顺序都是一致的，彻底避免 MySQL 行级死锁。
            Map<Long, BigDecimal> merchantAmountMap = new TreeMap<>();

            for (OrderItem item : orderItems) {
                Product product = productMapper.selectById(item.getProductId());
                if (product != null && product.getShopId() != null) {
                    Shop shop = shopMapper.selectById(product.getShopId());
                    // 确保商铺名称和归属正确，只有存在 merchantId 才进行分账
                    if (shop != null && shop.getMerchantId() != null) {
                        Long merchantId = shop.getMerchantId();
                        BigDecimal itemTotalAmount = item.getPrice().multiply(new BigDecimal(item.getQuantity()));

                        BigDecimal currentTotal = merchantAmountMap.getOrDefault(merchantId, BigDecimal.ZERO);
                        merchantAmountMap.put(merchantId, currentTotal.add(itemTotalAmount));
                    }
                }
            }

            // 1.统一打款：按排序后的商家 ID 依次执行 UPDATE
            for (Map.Entry<Long, BigDecimal> entry : merchantAmountMap.entrySet()) {
                Long merchantId = entry.getKey();
                // 2.强制保留两位小数，并使用 HALF_UP 四舍五入，防止多商品价格相加后出现多位小数导致 SQL 报错
                BigDecimal finalAmount = entry.getValue().setScale(2, java.math.RoundingMode.HALF_UP);

                UpdateWrapper<User> merchantUpdate = new UpdateWrapper<>();
                merchantUpdate.eq("id", merchantId)
                        .setSql("balance = IFNULL(balance, 0) + " + finalAmount.toPlainString());

                //  3.传入 new User() 空实体
                // 避免 MyBatis-Plus 的 MetaObjectHandler 在多次循环拦截时因 entity 为 null 而引发 NullPointerException
                userService.update(new User(), merchantUpdate);
            }
        }
    }
}