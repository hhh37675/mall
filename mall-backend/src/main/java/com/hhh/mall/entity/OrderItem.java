package com.hhh.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;

@Data
@TableName("order_item") // 对应数据库里的 order_item 表
public class OrderItem {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId; // 归属的订单ID

    private Long productId; // 商品ID

    private String productName; // 商品名称

    private String imgUrl; // 商品图片

    private BigDecimal price; // 下单时的单价

    private Integer quantity; // 购买数量

    private Long shopId;
}