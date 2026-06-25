package com.hhh.mall.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.hhh.mall.common.Result;
import com.hhh.mall.dto.UserLoginDTO;
import com.hhh.mall.entity.User;
import com.hhh.mall.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户控制器
 * 提供用户的注册、登录、信息修改等功能
 */
@RestController
@RequestMapping("/user")
@CrossOrigin
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    /**
     * 用户注册
     * @param userDTO 用户注册信息对象
     * @return Result<User> 包含注册成功后的用户信息的返回结果
     */
    @PostMapping("/register")
    public Result<User> register(@RequestBody UserLoginDTO userDTO) {
        try {
            User user = userService.register(userDTO);
            return Result.success(user);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户登录
     * @param userDTO 用户登录信息对象
     * @return Result<User> 包含登录成功后的用户信息的返回结果，已抹除密码
     */
    @PostMapping("/login")
    public Result<User> login(@RequestBody UserLoginDTO userDTO) {
        try {
            User user = userService.login(userDTO);
            user.setPassword(null);
            return Result.success(user);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 修改用户个人信息（昵称、邮箱、手机号）
     * @param user 用户信息对象，需包含用户 ID
     * @return Result<User> 包含更新后用户信息的返回结果，已抹除密码
     */
    @PostMapping("/update")
    public Result<User> updateUserInfo(@RequestBody User user) {
        if (user.getId() == null) {
            return Result.error("用户 ID 不能为空");
        }

        if (user.getPhone() != null && !user.getPhone().trim().isEmpty()) {
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("phone", user.getPhone());
            queryWrapper.ne("id", user.getId());
            long count = userService.count(queryWrapper);
            if (count > 0) return Result.error("该手机号已被其他账号绑定！");
        }

        userService.updateById(user);
        User updatedUser = userService.getById(user.getId());
        updatedUser.setPassword(null);
        return Result.success(updatedUser);
    }

    /**
     * 修改用户密码
     * @param params 请求参数，包含 id、oldPassword、newPassword
     * @return Result<String> 包含密码修改结果的返回信息
     */
    @PostMapping("/updatePassword")
    public Result<String> updatePassword(@RequestBody Map<String, String> params) {
        try {
            Long id = Long.parseLong(params.get("id"));
            String oldPassword = params.get("oldPassword");
            String newPassword = params.get("newPassword");

            User user = userService.getById(id);
            if (user == null) return Result.error("用户不存在");

            if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
                return Result.error("旧密码输入错误，请重新输入");
            }

            user.setPassword(passwordEncoder.encode(newPassword));
            userService.updateById(user);

            return Result.success("密码修改成功，请重新登录");
        } catch (Exception e) {
            return Result.error("操作失败：" + e.getMessage());
        }
    }
}