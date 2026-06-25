package com.hhh.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hhh.mall.entity.ProductComment;
import com.hhh.mall.vo.ProductCommentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface CommentMapper extends BaseMapper<ProductComment> {

    // 连表查询：查出评论本身 + 评论人信息 + 被回复人信息
    @Select("SELECT c.id, c.product_id as productId, c.user_id as userId, c.content, c.parent_id as parentId, " +
            "DATE_FORMAT(c.create_time, '%Y-%m-%d %H:%i') as time, " +
            "u.nickname, u.avatar, " +
            "tu.nickname as targetUser " +
            "FROM product_comment c " +
            "LEFT JOIN sys_user u ON c.user_id = u.id " +
            "LEFT JOIN sys_user tu ON c.target_user_id = tu.id " +
            "WHERE c.product_id = #{productId} " +
            "ORDER BY c.create_time ASC")
    List<ProductCommentVO> findAllWithUserInfo(Long productId);
}
