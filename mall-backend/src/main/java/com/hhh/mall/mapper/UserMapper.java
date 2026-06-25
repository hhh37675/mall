package com.hhh.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hhh.mall.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper // 关键注解：告诉 Spring Boot 这是一个 MyBatis 的 Mapper
public interface UserMapper extends BaseMapper<User> {
    // 这里什么都不用写！
    // MyBatis-Plus 已经帮你把 insert, delete, update, select 方法都写好了
}