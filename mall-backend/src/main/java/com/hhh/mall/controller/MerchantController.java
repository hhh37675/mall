package com.hhh.mall.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.hhh.mall.common.Result;
import com.hhh.mall.entity.*;
import com.hhh.mall.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/merchant")
@CrossOrigin
public class MerchantController {

    @Autowired private ProductMapper productMapper;
    @Autowired private OrderMapper orderMapper;
    @Autowired private OrderItemMapper orderItemMapper;
    @Autowired private ShopMapper shopMapper;

    /**
     * 获取商家店铺的统计数据
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getMerchantStats(@RequestParam Long userId) {
        // 1. 根据商家用户ID找到其关联的店铺
        QueryWrapper<Shop> shopQuery = new QueryWrapper<>();
        shopQuery.eq("merchant_id", userId);
        Shop shop = shopMapper.selectOne(shopQuery);

        // 如果该用户还没有注册店铺，返回友好的提示
        if (shop == null) return Result.error("您尚未开通店铺");

        Long shopId = shop.getId();
        Map<String, Object> data = new HashMap<>();

        // 2. 统计店铺商品总数
        QueryWrapper<Product> productQuery = new QueryWrapper<>();
        productQuery.eq("shop_id", shopId);
        long productCount = productMapper.selectCount(productQuery);

        // 3. 统计店铺参与的订单总数
        QueryWrapper<OrderItem> itemQuery = new QueryWrapper<>();
        itemQuery.select("DISTINCT order_id").eq("shop_id", shopId);
        List<OrderItem> involvedItems = orderItemMapper.selectList(itemQuery);
        long orderCount = involvedItems.size();

        // 4. 统计店铺总销售额和近7天趋势
        BigDecimal totalRevenue = BigDecimal.ZERO;
        List<String> dateList = new ArrayList<>();
        Map<String, BigDecimal> dailySalesMap = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();

        for (int i = 6; i >= 0; i--) {
            String dateStr = today.minusDays(i).format(DateTimeFormatter.ofPattern("MM-dd"));
            dateList.add(dateStr);
            dailySalesMap.put(dateStr, BigDecimal.ZERO);
        }

        // 获取该店铺卖出的所有商品记录
        QueryWrapper<OrderItem> revenueQuery = new QueryWrapper<>();
        revenueQuery.eq("shop_id", shopId);
        List<OrderItem> allShopItems = orderItemMapper.selectList(revenueQuery);

        for (OrderItem item : allShopItems) {
            Order order = orderMapper.selectById(item.getOrderId());
            // 仅统计已支付及以上的订单 (状态 1, 2, 3)
            if (order != null && order.getStatus() >= 1) {
                BigDecimal itemAmount = item.getPrice().multiply(new BigDecimal(item.getQuantity()));
                totalRevenue = totalRevenue.add(itemAmount);

                String dateStr = order.getCreateTime().format(DateTimeFormatter.ofPattern("MM-dd"));
                if (dailySalesMap.containsKey(dateStr)) {
                    dailySalesMap.put(dateStr, dailySalesMap.get(dateStr).add(itemAmount));
                }
            }
        }

        data.put("productCount", productCount);
        data.put("orderCount", orderCount);
        data.put("totalRevenue", totalRevenue);
        data.put("dateList", dateList);
        data.put("salesData", new ArrayList<>(dailySalesMap.values()));

        return Result.success(data);
    }

    /**
     * 获取商家的最近订单列表
     */
    @GetMapping("/orders")
    public Result<List<Order>> getMerchantOrders(@RequestParam Long userId) {
        // 1. 获取商家的店铺信息
        QueryWrapper<Shop> shopQuery = new QueryWrapper<>();
        shopQuery.eq("merchant_id", userId);
        Shop shop = shopMapper.selectOne(shopQuery);
        if (shop == null) return Result.success(new ArrayList<>());

        Long shopId = shop.getId();

        // 2. 找出包含该店铺商品的所有 order_id
        QueryWrapper<OrderItem> itemQuery = new QueryWrapper<>();
        itemQuery.select("DISTINCT order_id").eq("shop_id", shopId);
        List<OrderItem> items = orderItemMapper.selectList(itemQuery);

        if (items.isEmpty()) return Result.success(new ArrayList<>());

        List<Long> orderIds = new ArrayList<>();
        for (OrderItem item : items) {
            orderIds.add(item.getOrderId());
        }

        // 3. 查询这些订单的主表信息，并按时间倒序取最近 10 条
        QueryWrapper<Order> orderQuery = new QueryWrapper<>();
        orderQuery.in("id", orderIds).orderByDesc("create_time").last("LIMIT 10");

        List<Order> recentOrders = orderMapper.selectList(orderQuery);

        // 4. 为每个订单查出属于该商家的商品明细
        for (Order order : recentOrders) {
            QueryWrapper<OrderItem> detailQuery = new QueryWrapper<>();
            // 同时匹配 order_id 和 shop_id，防止看到别人店铺的商品
            detailQuery.eq("order_id", order.getId()).eq("shop_id", shopId);
            List<OrderItem> orderItems = orderItemMapper.selectList(detailQuery);

            order.setItems(orderItems); // 将查出的明细赋值给订单对象
            // 重新计算这个订单中，仅属于当前商家的真实收入金额
            BigDecimal merchantTotalAmount = BigDecimal.ZERO;
            for (OrderItem item : orderItems) {
                BigDecimal itemTotal = item.getPrice().multiply(new BigDecimal(item.getQuantity()));
                merchantTotalAmount = merchantTotalAmount.add(itemTotal);
            }
            order.setTotalAmount(merchantTotalAmount);
        }

        return Result.success(recentOrders);
    }
}