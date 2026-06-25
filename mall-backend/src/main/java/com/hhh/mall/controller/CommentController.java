package com.hhh.mall.controller;

import com.hhh.mall.common.Result;
import com.hhh.mall.entity.ProductComment;
import com.hhh.mall.service.CommentService;
import com.hhh.mall.vo.ProductCommentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 商品评论控制器
 * 提供商品评论的查询和发布功能
 */
@RestController
@RequestMapping("/product/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;

    /**
     * 获取商品的所有评论（树形结构）
     * @param productId 商品 ID
     * @return Result<?> 包含评论树形结构的返回结果
     */
    @GetMapping("/list")
    public Result<?> getList(@RequestParam Long productId) {
        List<ProductCommentVO> tree = commentService.getCommentTree(productId);
        return Result.success(tree);
    }

    /**
     * 发布评论或回复
     * @param comment 评论对象，需包含商品 ID、用户 ID 和评论内容
     * @return Result<?> 包含发布结果的返回信息
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody ProductComment comment) {
        if (comment.getProductId() == null || comment.getUserId() == null || comment.getContent() == null) {
            return Result.error("参数不完整");
        }
        commentService.addComment(comment);
        return Result.success("评论发布成功");
    }
}