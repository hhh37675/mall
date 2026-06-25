    package com.hhh.mall.controller;

    import com.alipay.easysdk.factory.Factory;
    import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
    import com.hhh.mall.common.Result;
    import com.hhh.mall.entity.User;
    import com.hhh.mall.service.OrderService;
    import com.hhh.mall.service.UserService;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.web.bind.annotation.*;

    import jakarta.servlet.http.HttpServletRequest;
    import java.math.BigDecimal;
    import java.util.HashMap;
    import java.util.Map;

    @RestController
    @RequestMapping("/alipay")
    public class AlipayController {

        @Autowired
        private UserService userService;
        @Autowired
        private OrderService orderService; // 注入 OrderService

        /**
         * 1. 发起充值请求
         */
        @PostMapping("/recharge")
        public Result<String> recharge(@RequestParam Long userId, @RequestParam String amount) {
            try {
                // 充值单号加个 RECHARGE_ 前缀，方便回调时区分是购物还是充值
                String outTradeNo = "RECHARGE_" + userId + "_" + System.currentTimeMillis();
                String returnUrl = "http://localhost:5173/profile"; // 充值成功跳回个人中心

                String formHtml = Factory.Payment.Page().pay("商城余额充值", outTradeNo, amount, returnUrl).getBody();
                return Result.success(formHtml);
            } catch (Exception e) {
                return Result.error("生成充值链接失败：" + e.getMessage());
            }
        }

        /**
         * 2. 充值异步回调 (支付宝通知充值成功)
         */
        @PostMapping("/notify")
        public String alipayNotify(HttpServletRequest request) {
            System.out.println("====== 收到支付宝回调请求！ ======");
            try {
                Map<String, String[]> parameterMap = request.getParameterMap();
                Map<String, String> params = new HashMap<>();
                for (String key : parameterMap.keySet()) {
                    params.put(key, parameterMap.get(key)[0]);
                }

                if (Factory.Payment.Common().verifyNotify(params)) {
                    String tradeStatus = params.get("trade_status");

                    // 只要是支付成功，统统交给 OrderService 强大的 handlePaySuccess 去分流处理
                    if ("TRADE_SUCCESS".equals(tradeStatus)) {
                        String outTradeNo = params.get("out_trade_no");
                        String totalAmount = params.get("total_amount");

                        // 你的 OrderService 已经具备了区分 RECHARGE_ 和普通订单的能力
                        orderService.handlePaySuccess(outTradeNo, totalAmount);
                    }

                }
                return "failure";
            } catch (Exception e) {
                e.printStackTrace();
                return "failure";
            }
        }

        /**
         * 3. 提现到支付宝账号
         */
        @PostMapping("/withdraw")
        public Result<String> withdraw(@RequestParam Long userId,
                                       @RequestParam BigDecimal amount,
                                       @RequestParam String alipayAccount) {
            try {
                User user = userService.getById(userId);
                // 校验余额
                if (user == null || user.getBalance() == null || user.getBalance().compareTo(amount) < 0) {
                    return Result.error("余额不足或用户不存在！");
                }

                // 1. 先扣除用户的商城余额
                UpdateWrapper<User> updateWrapper = new UpdateWrapper<>();
                updateWrapper.eq("id", userId).setSql("balance = balance - " + amount);
                userService.update(updateWrapper);

                // 2. 构造支付宝单笔转账参数 (放进 Map 里)
                String outBizNo = "WITHDRAW_" + userId + "_" + System.currentTimeMillis();
                Map<String, Object> bizParams = new HashMap<>();
                bizParams.put("out_biz_no", outBizNo);
                bizParams.put("trans_amount", amount.toString());
                bizParams.put("product_code", "TRANS_ACCOUNT_NO_PWD"); // 单笔无密转账
                bizParams.put("biz_scene", "DIRECT_TRANSFER");

                Map<String, Object> payeeInfo = new HashMap<>();
                payeeInfo.put("identity", alipayAccount); // 目标支付宝账号(沙箱买家账号)
                payeeInfo.put("identity_type", "ALIPAY_LOGON_ID");
                payeeInfo.put("name", "沙箱环境");
                bizParams.put("payee_info", payeeInfo);
                bizParams.put("remark", "商城余额提现");

                // 3. 🔥 正确的 EasySDK 泛化调用方式
                com.alipay.easysdk.util.generic.models.AlipayOpenApiGenericResponse response =
                        Factory.Util.Generic().execute("alipay.fund.trans.uni.transfer", null, bizParams);

                // 4. 判断转账结果 (10000 并且 Success 表示成功)
                if ("10000".equals(response.code) && "Success".equalsIgnoreCase(response.msg)) {
                    return Result.success("提现成功，资金已转入您的支付宝！");
                } else {
                    // 打印失败的具体原因，方便排查
                    System.err.println("支付宝转账失败：" + response.subCode + " - " + response.subMsg);

                    // 如果支付宝转账失败，把刚刚扣的余额还给用户
                    UpdateWrapper<User> rollback = new UpdateWrapper<>();
                    rollback.eq("id", userId).setSql("balance = balance + " + amount);
                    userService.update(rollback);
                    return Result.error("提现失败：" + response.subMsg);
                }

            } catch (Exception e) {
                e.printStackTrace();
                return Result.error("提现系统异常：" + e.getMessage());
            }
        }
    }