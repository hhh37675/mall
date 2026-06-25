package com.hhh.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hhh.mall.entity.Order;

public interface OrderService extends IService<Order> {

    String createOrder(Long userId, Long addressId);

    void deleteOrder(Long orderId);

    void handlePaySuccess(String outTradeNo, String totalAmount);
}