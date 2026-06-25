package com.hhh.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal; // 必须引入这个包

@Data
@TableName("product")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String imgUrl;
    private String detail;
    private BigDecimal price;
    private String category;
    private Long shopId;
    private Integer stock;
    @TableField(exist = false)
    private String shopName;
}