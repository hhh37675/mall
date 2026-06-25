package com.hhh.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hhh.mall.entity.Product;
import com.hhh.mall.entity.Shop;
import com.hhh.mall.mapper.ProductMapper;
import com.hhh.mall.mapper.ShopMapper;
import com.hhh.mall.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Autowired
    private ShopMapper shopMapper; // 注入商家映射器

    @Autowired
    private RedisTemplate<String, Object> redisTemplate; // 注入 RedisTemplate

    // 定义商品缓存的统一前缀
    private static final String PRODUCT_CACHE_PREFIX = "mall:product:";

    /**
     * 重写 MyBatis-Plus 的 getById 方法，加入 Redis 缓存逻辑
     * 适用于商品详情页的高频访问
     */
    @Override
    public Product getById(Serializable id) {
        String cacheKey = PRODUCT_CACHE_PREFIX + id;

        // 1. 优先从 Redis 中尝试获取缓存
        Product cachedProduct = (Product) redisTemplate.opsForValue().get(cacheKey);
        if (cachedProduct != null) {
            // 处理缓存穿透放入的空对象（如果取出来的对象没有主键，说明是咱们故意放的空数据）
            if (cachedProduct.getId() == null) {
                return null;
            }
            return cachedProduct; // 命中真实缓存，直接返回
        }

        // 2. 缓存未命中，调用父类方法查数据库
        Product product = super.getById(id);

        // 3. 将查询结果回写到 Redis
        if (product != null) {
            // 正常数据，缓存 1 小时（这里的时间可以按需调整）
            redisTemplate.opsForValue().set(cacheKey, product, 1, TimeUnit.HOURS);
        } else {
            // 防止缓存穿透：数据库中也没有该商品，向 Redis 中存入一个空对象，只存 5 分钟
            redisTemplate.opsForValue().set(cacheKey, new Product(), 5, TimeUnit.MINUTES);
        }

        return product;
    }

    /**
     * 实现接口中定义的 updateProduct 方法
     * 注意：采用 Cache-Aside Pattern，更新数据库后，立刻删除缓存！
     */
    @Override
    public boolean updateProduct(Product product) {
        // 1. 先更新数据库
        boolean success = this.updateById(product);

        // 2. 如果更新成功，删除 Redis 中的缓存
        if (success && product.getId() != null) {
            String cacheKey = PRODUCT_CACHE_PREFIX + product.getId();
            redisTemplate.delete(cacheKey);
        }

        return success;
    }

    public Page<Product> findPage(Page<Product> page, String keyword, String category) {
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.like("name", keyword);
        }
        if (category != null && !category.isEmpty()) {
            queryWrapper.eq("category", category);
        }

        // 执行分页查询
        Page<Product> productPage = baseMapper.selectPage(page, queryWrapper);
        List<Product> records = productPage.getRecords();

        // 核心修改：循环填充商家名称
        for (Product product : records) {
            if (product.getShopId() != null) {
                Shop shop = shopMapper.selectById(product.getShopId());
                if (shop != null) {
                    product.setShopName(shop.getShopName());
                }
            }
        }

        return productPage;
    }
}