package com.hhh.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hhh.mall.entity.Cart;
import com.hhh.mall.entity.Product;
import com.hhh.mall.mapper.CartMapper;
import com.hhh.mall.service.CartService;
import com.hhh.mall.service.ProductService;
import com.hhh.mall.vo.CartVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class CartServiceImpl extends ServiceImpl<CartMapper, Cart> implements CartService {

    // 核心修改 1：注入 ProductService 而不是 Mapper，为了复用商品的 Redis 缓存！
    @Autowired
    private ProductService productService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // 购物车在 Redis 中的 Key 前缀
    private static final String CART_CACHE_PREFIX = "mall:cart:";

    @Override
    public void addToCart(Long userId, Long productId) {
        QueryWrapper<Cart> query = new QueryWrapper<>();
        query.eq("user_id", userId).eq("product_id", productId);
        Cart existCart = this.getOne(query);

        Cart cartToCache; // 用于存入 Redis 的对象

        if (existCart != null) {
            existCart.setQuantity(existCart.getQuantity() + 1);
            this.updateById(existCart);
            cartToCache = existCart;
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(productId);
            cart.setQuantity(1);
            cart.setCreateTime(LocalDateTime.now()); // 确保时间不为空
            this.save(cart);
            cartToCache = cart;
        }

        // 2：写入数据库后，同步将该条购物车记录写入 Redis Hash
        String redisKey = CART_CACHE_PREFIX + userId;
        redisTemplate.opsForHash().put(redisKey, productId.toString(), cartToCache);
    }

    @Override
    public List<CartVo> getMyCart(Long userId) {
        String redisKey = CART_CACHE_PREFIX + userId;
        List<Cart> cartList = new ArrayList<>();

        // 3：优先从 Redis Hash 中提取购物车列表
        Map<Object, Object> redisHash = redisTemplate.opsForHash().entries(redisKey);

        if (redisHash != null && !redisHash.isEmpty()) {
            // Redis 命中，直接转换
            for (Object value : redisHash.values()) {
                cartList.add((Cart) value);
            }
            // 按照创建时间降序排序，保证展示顺序与之前一致
            cartList.sort((c1, c2) -> c2.getCreateTime().compareTo(c1.getCreateTime()));
        } else {
            // Redis 未命中，查询数据库
            QueryWrapper<Cart> query = new QueryWrapper<>();
            query.eq("user_id", userId);
            query.orderByDesc("create_time");
            cartList = this.list(query);

            // 将查询到的结果回写到 Redis，设置 30 天过期（购物车数据一般保存较久）
            if (cartList != null && !cartList.isEmpty()) {
                Map<String, Object> mapToCache = new HashMap<>();
                for (Cart cart : cartList) {
                    mapToCache.put(cart.getProductId().toString(), cart);
                }
                redisTemplate.opsForHash().putAll(redisKey, mapToCache);
                redisTemplate.expire(redisKey, 30, TimeUnit.DAYS);
            }
        }

        // 组装视图对象
        List<CartVo> result = new ArrayList<>();
        for (Cart cart : cartList) {
            // 4：调用 productService.getById。由于前面我们重写了这个方法，
            // 商品详情会自动从 Redis 中获取！彻底解放数据库！
            Product product = productService.getById(cart.getProductId());
            if (product != null) {
                CartVo vo = new CartVo();
                BeanUtils.copyProperties(cart, vo);

                vo.setProductName(product.getName());
                vo.setPrice(product.getPrice());
                vo.setImgUrl(product.getImgUrl());

                result.add(vo);
            }
        }
        return result;
    }

    @Override
    public void deleteCartItem(Long userId, Long productId) {
        // 1. 无视是否存在，强制删除数据库中的记录
        QueryWrapper<Cart> query = new QueryWrapper<>();
        query.eq("user_id", userId).eq("product_id", productId);
        this.remove(query);

        // 2. 无视数据库结果，强制清理 Redis 缓存
        String redisKey = CART_CACHE_PREFIX + userId;
        redisTemplate.opsForHash().delete(redisKey, productId.toString());
    }

    @Override
    public void updateQuantity(Long cartId, Integer quantity) {
        // 1. 查询购物车记录
        Cart cart = this.getById(cartId);
        if (cart == null) {
            throw new RuntimeException("购物车记录不存在");
        }

        // 2. 校验库存防超卖
        Product product = productService.getById(cart.getProductId());
        if (product == null) {
            throw new RuntimeException("商品已下架");
        }
        if (product.getStock() < quantity) {
            throw new RuntimeException("库存不足，当前仅剩 " + product.getStock() + " 件");
        }

        // 3. 更新 MySQL 数据库
        cart.setQuantity(quantity);
        this.updateById(cart);

        // 4. 同步更新 Redis 缓存
        String redisKey = CART_CACHE_PREFIX + cart.getUserId();
        redisTemplate.opsForHash().put(redisKey, cart.getProductId().toString(), cart);
    }
}