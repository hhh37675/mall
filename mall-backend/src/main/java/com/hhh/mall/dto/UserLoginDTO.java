package com.hhh.mall.dto;

import lombok.Data;

/**
 * 专门用来接收前端登录/注册参数的类
 */
@Data
public class UserLoginDTO {
    private String username;
    private String password;
    private Integer role;
    private String nickname;
    private String phone;
    private String email;
}