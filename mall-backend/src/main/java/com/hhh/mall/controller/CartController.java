package com.hhh.mall.controller;

import com.hhh.mall.common.Result;
import com.hhh.mall.entity.User;
import com.hhh.mall.service.CartService;
import com.hhh.mall.service.UserService;
import com.hhh.mall.vo.CartVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 购物车控制器
 * 提供购物车的添加、查询、删除等功能
 */
@RestController
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private UserService userService;

    /**
     * 添加商品到购物车
     * @param userId 用户 ID
     * @param productId 商品 ID
     * @return Result<String> 包含添加结果的返回信息
     */
    @GetMapping("/add")
    public Result<String> add(Long userId, Long productId) {
        User user = userService.getById(userId);
        if (user != null && user.getRole() == 2) {
            return Result.error("尊贵的商家，请注册买家账号进行购物！");
        }

        cartService.addToCart(userId, productId);
        return Result.success("已加入购物车");
    }

    /**
     * 查询用户的购物车列表
     * @param userId 用户 ID
     * @return Result<List<CartVo>> 包含购物车商品列表的返回结果
     */
    @GetMapping("/list")
    public Result<List<CartVo>> list(Long userId) {
        List<CartVo> list = cartService.getMyCart(userId);
        return Result.success(list);
    }

    /**
     * 删除购物车中的商品
     * @param id 购物车记录 ID
     * @return Result<String> 包含删除结果的返回信息
     */
    @GetMapping("/delete")
    public Result<String> delete(@RequestParam Long userId, @RequestParam Long productId) {
        cartService.deleteCartItem(userId, productId);
        return Result.success("删除成功");
    }

    @GetMapping("/updateQuantity")
    public Result<String> updateQuantity(Long cartId, Integer quantity) {
        try {
            cartService.updateQuantity(cartId, quantity);
            return Result.success("数量更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage()); // 抛出库存不足等错误
        }
    }
}