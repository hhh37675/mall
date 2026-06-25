package com.hhh.mall.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hhh.mall.common.Result;
import com.hhh.mall.entity.Product;
import com.hhh.mall.entity.Shop;            // 🔥 新增导入 Shop 实体类
import com.hhh.mall.entity.User;
import com.hhh.mall.mapper.ShopMapper;     // 🔥 新增导入 ShopMapper
import com.hhh.mall.service.ProductService;
import com.hhh.mall.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 后台系统管理控制器
 * 提供管理员对用户和商品的全面管理功能
 */
@RestController
@RequestMapping("/admin/system")
@CrossOrigin
public class AdminSystemController {

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    // 🔥 核心修改 1：注入 ShopMapper，用于在后续查询商家名称
    @Autowired
    private ShopMapper shopMapper;

    @GetMapping("/users")
    public Result<Page<User>> getUserList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        Page<User> page = new Page<>(current, size);
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like("nickname", keyword).or().like("phone", keyword);
        }
        wrapper.orderByDesc("id");
        Page<User> userPage = userService.page(page, wrapper);
        userPage.getRecords().forEach(u -> u.setPassword(null));
        return Result.success(userPage);
    }

    /**
     * 管理员强制更新用户信息
     * @param user 用户信息对象
     * @return Result<String> 包含更新结果的返回信息
     */
    @PostMapping("/user/update")
    public Result<String> updateUser(@RequestBody User user) {
        userService.updateById(user);
        return Result.success("用户资料更新成功");
    }

    /**
     * 管理员强制删除用户
     * @param id 用户 ID
     * @return Result<String> 包含删除结果的返回信息
     */
    @PostMapping("/user/delete/{id}")
    public Result<String> deleteUser(@PathVariable Long id) {
        userService.removeById(id);
        return Result.success("用户已彻底删除");
    }

    // ==================== 商品管理 CRUD ====================

    /**
     * 获取所有商品列表（管理员视角，包含未审核的商品）
     * @param current 当前页码，默认为 1
     * @param size 每页大小，默认为 10
     * @param keyword 搜索关键词，可按商品名称模糊查询
     * @return Result<Page<Product>> 包含商品分页数据的返回结果
     */
    @GetMapping("/products")
    public Result<Page<Product>> getProductList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {

        Page<Product> page = new Page<>(current, size);
        QueryWrapper<Product> wrapper = new QueryWrapper<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like("name", keyword);
        }
        wrapper.orderByDesc("create_time");

        // 先查询出商品的分页数据
        Page<Product> productPage = productService.page(page, wrapper);

        // 🔥 核心修改 2：遍历商品列表，根据 shopId 关联查询 shopName 并赋值
        for (Product product : productPage.getRecords()) {
            if (product.getShopId() != null) {
                Shop shop = shopMapper.selectById(product.getShopId());
                if (shop != null) {
                    product.setShopName(shop.getShopName());
                }
            }
        }

        // 返回包含完整 shopName 数据的分页结果
        return Result.success(productPage);
    }

    /**
     * 管理员强制更新商品信息
     * @param product 商品信息对象
     * @return Result<String> 包含更新结果的返回信息
     */
    @PostMapping("/product/update")
    public Result<String> updateProduct(@RequestBody Product product) {
        productService.updateById(product);
        return Result.success("商品信息更新成功");
    }

    /**
     * 管理员强制下架或删除商品
     * @param id 商品 ID
     * @return Result<String> 包含删除结果的返回信息
     */
    @PostMapping("/product/delete/{id}")
    public Result<String> deleteProduct(@PathVariable Long id) {
        productService.removeById(id);
        return Result.success("商品已强制下架并删除");
    }
}