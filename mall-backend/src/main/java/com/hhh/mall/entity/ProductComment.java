package com.hhh.mall.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("product_comment")
public class ProductComment {
    @TableId(type = IdType.AUTO)

    private Long id;

    private Long productId;

    private Long userId;

    private String content;

    private Long parentId;// 父评论ID，主评论为null

    private Long targetUserId;// 被回复人的ID (可选)

    private Date createTime;
}