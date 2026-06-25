package com.hhh.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hhh.mall.entity.Cart;
import com.hhh.mall.vo.CartVo;
import java.util.List;

public interface CartService extends IService<Cart> {

    void addToCart(Long userId, Long productId);

    List<CartVo> getMyCart(Long userId);

    void deleteCartItem(Long userId, Long productId);

    void updateQuantity(Long cartId, Integer quantity);
}