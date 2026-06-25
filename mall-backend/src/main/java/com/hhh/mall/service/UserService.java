package com.hhh.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hhh.mall.dto.UserLoginDTO;
import com.hhh.mall.entity.User;

public interface UserService extends IService<User> {

    // 注册功能
    User register(UserLoginDTO userDTO);

    // 登录功能
    User login(UserLoginDTO userDTO);
}