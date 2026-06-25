package com.hhh.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("shop") // 对应数据库里的 shop 表
public class Shop {
    @TableId(type = IdType.AUTO)

    private Long id;

    private Long merchantId; // 商家ID (关联用户表)

    private String shopName; // 店铺名

    private String description; // 店铺描述

    private Integer status; // 0-待审核 1-审核通过 2-驳回

    private LocalDateTime createTime;
}