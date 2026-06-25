package com.hhh.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("sys_order") // 对应数据库里的 sys_order 表
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String orderNo; // 订单号

    private BigDecimal totalAmount; // 总金额

    private Integer status; // 0-未支付 1-已支付 2-已发货 3-已完成

    private String receiverName; // 收货人

    private String receiverPhone; // 电话

    private String address; // 地址

    private LocalDateTime createTime;

    @TableField(exist = false) // 告诉 MyBatis-Plus 数据库里没有这个字段，不要用它去拼 SQL
    private List<OrderItem> items;
}