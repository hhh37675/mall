package com.hhh.mall.service;

import com.hhh.mall.entity.ProductComment;
import com.hhh.mall.vo.ProductCommentVO;

import java.util.List;

public interface CommentService {

    List<ProductCommentVO> getCommentTree(Long productId);

    void addComment(ProductComment comment);
}