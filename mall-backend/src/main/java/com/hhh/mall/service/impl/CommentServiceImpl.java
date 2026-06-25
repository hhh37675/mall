package com.hhh.mall.service.impl;

import com.hhh.mall.entity.ProductComment;
import com.hhh.mall.mapper.CommentMapper;
import com.hhh.mall.service.CommentService;
import com.hhh.mall.vo.ProductCommentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商品评论服务实现类
 * 提供评论的查询和发布功能
 */
@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    /**
     * 获取商品的评论树形结构
     * 将主评论和回复组装成树形结构返回
     * @param productId 商品 ID
     * @return List<ProductCommentVO> 包含树形评论列表的结果
     */
    @Override
    public List<ProductCommentVO> getCommentTree(Long productId) {
        List<ProductCommentVO> allComments = commentMapper.findAllWithUserInfo(productId);

        List<ProductCommentVO> mainComments = allComments.stream()
                .filter(c -> c.getParentId() == null || c.getParentId() == 0)
                .collect(Collectors.toList());

        Map<Long, List<ProductCommentVO>> repliesMap = allComments.stream()
                .filter(c -> c.getParentId() != null && c.getParentId() != 0)
                .collect(Collectors.groupingBy(ProductCommentVO::getParentId));

        mainComments.forEach(main -> {
            main.setReplies(repliesMap.getOrDefault(main.getId(), new ArrayList<>()));
        });

        return mainComments;
    }

    /**
     * 添加评论
     * @param comment 评论对象
     */
    @Override
    public void addComment(ProductComment comment) {
        comment.setCreateTime(new Date());
        commentMapper.insert(comment);
    }
}
