package com.hhh.mall.controller;

import com.alipay.easysdk.factory.Factory;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.hhh.mall.common.Result;
import com.hhh.mall.entity.Order;
import com.hhh.mall.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 订单控制器
 * 提供订单的创建、查询、删除以及支付宝沙箱支付与回调功能
 */
@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // 从 application.yml 读取支付成功后的前端跳转地址，如果不配默认跳到 localhost:5173/order
    @Value("${alipay.returnUrl:http://localhost:5173/order}")
    private String returnUrl;

    /**
     * 创建订单
     * @param userId 用户 ID
     * @param addressId 收货地址 ID
     * @return Result<String> 包含订单编号的返回结果
     */
    @PostMapping("/create")
    public Result<String> create(@RequestParam Long userId, @RequestParam Long addressId) {
        try {
            String orderNo = orderService.createOrder(userId, addressId);
            return Result.success(orderNo);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询用户的订单列表
     * @param userId 用户 ID
     * @return Result<List<Order>> 包含订单列表的返回结果
     */
    @GetMapping("/list")
    public Result<List<Order>> list(@RequestParam Long userId) {
        QueryWrapper<Order> query = new QueryWrapper<>();
        query.eq("user_id", userId);
        query.orderByDesc("create_time");
        return Result.success(orderService.list(query));
    }

    /**
     * 发起支付宝沙箱支付
     * @param orderNo 订单编号
     * @return Result<String> 返回的是支付宝生成的 HTML 表单代码
     */
    @PostMapping("/pay")
    public Result<String> pay(@RequestParam String orderNo) {
        try {
            QueryWrapper<Order> query = new QueryWrapper<>();
            query.eq("order_no", orderNo);
            Order order = orderService.getOne(query);

            if (order == null) {
                return Result.error("订单不存在");
            }
            if (order.getStatus() != 0) {
                return Result.error("订单已支付或状态异常，请勿重复支付");
            }

            // 调用支付宝 EasySDK，生成支付表单 HTML
            // 参数依次为：订单标题、商户订单号、总金额、支付成功后跳转的页面地址
            String formHtml = Factory.Payment.Page().pay(
                    "商城购物订单",
                    order.getOrderNo(),
                    order.getTotalAmount().toString(),
                    returnUrl
            ).getBody();

            // 将这段 HTML 包在 Result 中返回给前端
            return Result.success(formHtml);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("生成支付链接失败：" + e.getMessage());
        }
    }

    /**
     * 支付宝异步回调接口
     */
    @PostMapping("/alipay/notify")
    public String alipayNotify(HttpServletRequest request) {
        try {
            // 1. 获取支付宝传递过来的所有参数
            Map<String, String[]> parameterMap = request.getParameterMap();
            Map<String, String> params = new HashMap<>();
            for (String key : parameterMap.keySet()) {
                params.put(key, parameterMap.get(key)[0]);
            }

            // 2. 调用 SDK 验证签名
            Boolean signVerified = Factory.Payment.Common().verifyNotify(params);

            if (signVerified) {
                String tradeStatus = params.get("trade_status");

                // 只有支付成功才去修改数据库状态
                if ("TRADE_SUCCESS".equals(tradeStatus)) {

                    // 声明并获取 outTradeNo 和 totalAmount
                    String outTradeNo = params.get("out_trade_no");
                    String totalAmount = params.get("total_amount");

                    // 将单号和金额一起传给业务层
                    orderService.handlePaySuccess(outTradeNo, totalAmount);
                }
                return "success";
            } else {
                System.err.println("支付宝异步回调验签失败！有人可能在伪造请求！");
                return "failure";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "failure";
        }
    }

    /**
     * 删除订单
     * @param orderId 订单 ID
     * @return Result<String> 包含删除结果的返回信息
     */
    @GetMapping("/delete")
    public Result<String> delete(@RequestParam Long orderId) {
        try {
            orderService.deleteOrder(orderId);
            return Result.success("订单删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}