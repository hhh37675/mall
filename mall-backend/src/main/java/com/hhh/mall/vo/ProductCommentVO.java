package com.hhh.mall.vo;

import lombok.Data;
import java.util.List;

@Data
public class ProductCommentVO {
    private Long id;
    private Long productId;
    private Long userId;
    private String content;
    private Long parentId;

    // 关联查出来的用户信息
    private String nickname;
    private String avatar;
    private String time;

    // 被回复人的昵称 (如果是子评论回复子评论)
    private String targetUser;

    // 存放该主评论下的所有子评论
    private List<ProductCommentVO> replies;
}
