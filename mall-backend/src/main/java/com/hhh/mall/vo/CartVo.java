package com.hhh.mall.vo;

import com.hhh.mall.entity.Cart;
import lombok.Data;
import java.math.BigDecimal;

/**
 * 购物车展示对象
 * 必须包含商品名称、价格、图片
 */
@Data // 关键：这个注解会自动生成 setImgUrl 等方法
public class CartVo extends Cart {

    // 商品名称
    private String productName;

    // 商品单价
    private BigDecimal price;

    // 🔥 关键修复：补上这个字段，报错就会消失
    private String imgUrl;
}