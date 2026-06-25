package com.hhh.mall.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.hhh.mall.common.Result;
import com.hhh.mall.entity.Product;
import com.hhh.mall.entity.Shop;
import com.hhh.mall.entity.User;
import com.hhh.mall.mapper.ShopMapper;
import com.hhh.mall.service.ProductService;
import com.hhh.mall.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.ArrayList;
import java.util.List;

/**
 * 商品控制器
 * 提供商品的查询、上架、修改、删除等功能
 */
@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private UserService userService;

    @Autowired
    private ShopMapper shopMapper;

    /**
     * 获取商品列表（支持分页和搜索）
     * 支持无参数查询所有商品，也支持按关键词搜索
     * @param pageNum 当前页码，默认为 1
     * @param pageSize 每页大小，默认为 10
     * @param keyword 搜索关键词，可按商品名称模糊查询
     * @return Result<Page<Product>> 包含商品分页数据的返回结果
     */
    @GetMapping("/list")
    public Result<Page<Product>> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                      @RequestParam(defaultValue = "10") Integer pageSize,
                                      @RequestParam(required = false) String keyword,
                                      @RequestParam(required = false) String category,
                                      @RequestParam(required = false) Long shopId) {
        Page<Product> pageInfo = new Page<>(pageNum, pageSize);
        QueryWrapper<Product> query = new QueryWrapper<>();

        // 关键词模糊搜索
        if (keyword != null && !keyword.trim().isEmpty()) {
            query.like("name", keyword);
        }

        // 按分类精准过滤
        if (category != null && !category.trim().isEmpty() && !"全部".equals(category)) {
            query.eq("category", category);
        }

        // 2. 按店铺 ID 隔离数据
        if (shopId != null) {
            query.eq("shop_id", shopId);
        }

        query.orderByDesc("id"); // 新发布的在前
        Page<Product> resultPage = productService.page(pageInfo, query);

        // 遍历商品列表，根据 shopId 关联查询 shopName 并赋值给前台
        for (Product product : resultPage.getRecords()) {
            if (product.getShopId() != null) {
                Shop shop = shopMapper.selectById(product.getShopId());
                if (shop != null) {
                    product.setShopName(shop.getShopName());
                }
            }
        }

        return Result.success(resultPage);
    }

    /**
     * 商家或管理员上架新商品# 首次使用需要配置用户信息
     * @param product 商品信息对象
     * @param operatorId 操作人 ID
     * @return Result<String> 包含上架结果的返回信息
     */
    @PostMapping("/add")
    public Result<String> add(@RequestBody Product product, @RequestParam Long operatorId) {
        User user = userService.getById(operatorId);
        if (user == null) return Result.error("用户不存在");

        if (user.getRole() == 0) return Result.error("买家无权上架商品");

        if (user.getRole() == 2) {
            QueryWrapper<Shop> query = new QueryWrapper<>();
            query.eq("merchant_id", operatorId);
            Shop shop = shopMapper.selectOne(query);

            if (shop == null) return Result.error("您还没有创建店铺，请先去创建店铺！");

            product.setShopId(shop.getId());
        }

        productService.save(product);
        return Result.success("上架成功");
    }

    /**
     * 商家查询自己的商品列表
     * @param merchantId 商家 ID
     * @return Result<List<Product>> 包含商品列表的返回结果
     */
    @GetMapping("/my-list")
    public Result<List<Product>> getMyProducts(@RequestParam Long merchantId) {
        QueryWrapper<Shop> shopQuery = new QueryWrapper<>();
        shopQuery.eq("merchant_id", merchantId);
        Shop shop = shopMapper.selectOne(shopQuery);

        if (shop == null) return Result.success(new ArrayList<>());

        QueryWrapper<Product> productQuery = new QueryWrapper<>();
        productQuery.eq("shop_id", shop.getId());
        productQuery.orderByDesc("id");

        return Result.success(productService.list(productQuery));
    }

    /**
     * 修改商品信息
     * @param product 商品信息对象，需包含商品 ID
     * @return Result<String> 包含修改结果的返回信息
     */
    @PostMapping("/update")
    public Result<String> update(@RequestBody Product product) {
        if (product.getId() == null) {
            return Result.error("商品 ID 不能为空");
        }

        // Redis 缓存逻辑的 updateProduct 方法
        boolean success = productService.updateProduct(product);
        return success ? Result.success("修改成功") : Result.error("修改失败，商品可能不存在");
    }

    /**
     * 删除商品
     * @param id 商品 ID
     * @return Result<String> 包含删除结果的返回信息
     */
    @GetMapping("/delete")
    public Result<String> delete(@RequestParam Long id) {
        boolean success = productService.removeById(id);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }

    /**
     * 获取商品详情
     * @param id 商品 ID
     * @return Result<Product> 包含商品详情的返回结果，含店铺名称
     */
    @GetMapping("/detail")
    public Result<Product> detail(@RequestParam Long id) {
        Product product = productService.getById(id);
        if (product == null) {
            return Result.error("商品不存在");
        }

        if (product.getShopId() != null) {
            Shop shop = shopMapper.selectById(product.getShopId());
            if (shop != null) {
                product.setShopName(shop.getShopName());
            }
        } else {
            product.setShopName("平台自营");
        }

        return Result.success(product);
    }
}