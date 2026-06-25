package com.hhh.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hhh.mall.dto.UserLoginDTO;
import com.hhh.mall.entity.User;
import com.hhh.mall.mapper.UserMapper;
import com.hhh.mall.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Random;

/**
 * 用户服务实现类
 * 提供用户的注册、登录等功能，支持密码加密和唯一 UID 生成
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    /**
     * 用户注册
     * 校验手机号唯一性，加密密码，自动生成默认昵称和 UID
     * @param userDTO 用户注册信息对象
     * @return User 注册成功后的用户对象
     */
    @Override
    public User register(UserLoginDTO userDTO) {
        String phone = userDTO.getPhone() != null && !userDTO.getPhone().trim().isEmpty() ? userDTO.getPhone() : userDTO.getUsername();

        // 基础判空
        if (phone == null || phone.trim().isEmpty()) {
            throw new RuntimeException("账号/手机号不能为空！");
        }

        // 格式验证：手机号 (匹配中国大陆 11 位手机号)
        String phoneRegex = "^1[3-9]\\d{9}$";
        if (!phone.matches(phoneRegex)) {
            throw new RuntimeException("手机号格式不正确，请输入有效的11位手机号！");
        }


        // 格式验证：邮箱 (非必填项，但如果有填就必须合法)
        if (userDTO.getEmail() != null && !userDTO.getEmail().trim().isEmpty()) {
            String emailRegex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
            if (!userDTO.getEmail().matches(emailRegex)) {
                throw new RuntimeException("邮箱格式不正确！");
            }
        }

        //  唯一性校验 (已移除原代码中的重复判断)
        if (this.getOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone)) != null) {
            throw new RuntimeException("该手机号已被注册，请直接登录！");
        }

        // 构造 User 实体入库
        User user = new User();
        user.setPhone(phone);
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));

        if (userDTO.getNickname() != null && !userDTO.getNickname().trim().isEmpty()) {
            user.setNickname(userDTO.getNickname());
        } else {
            String maskedPhone = phone.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
            user.setNickname("用户" + maskedPhone);
        }

        user.setEmail(userDTO.getEmail());
        user.setRole(userDTO.getRole() == null ? 0 : userDTO.getRole());

        String uid = generateUniqueUid();
        user.setUid(uid);

        this.save(user);
        return user;
    }

    /**
     * 用户登录
     * 根据手机号查询用户并验证密码
     * @param userDTO 用户登录信息对象
     * @return User 登录成功的用户对象
     */
    @Override
    public User login(UserLoginDTO userDTO) {
        // 1. 获取前端传来的账号和密码
        String account = userDTO.getUsername();
        String password = userDTO.getPassword();

        if (account == null || password == null) {
            throw new RuntimeException("账号或密码不能为空");
        }

        // 2. 构建查询条件
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();

        // 3. 使用正则判断账号类型
        if (account.contains("@")) {
            // 包含 @ 符号，判断为【邮箱登录】
            queryWrapper.eq(User::getEmail, account);

        } else if (account.matches("^1[3-9]\\d{9}$")) {
            // 纯数字且符合国内11位手机号规则，判断为【手机号登录】
            queryWrapper.eq(User::getPhone, account);

        } else {
            // 都不符合，兜底作为普通的【用户名登录】
            queryWrapper.eq(User::getNickname, account);
        }

        // 4. 去数据库查询用户
        User user = this.getOne(queryWrapper);

        // 5. 校验用户是否存在
        if (user == null) {
            throw new RuntimeException("账号不存在或输入错误");
        }

        // 6. 校验密码
        if (!passwordEncoder.matches(userDTO.getPassword(), user.getPassword())) {
            throw new RuntimeException("密码错误！");
        }

        // 7. 返回用户对象
        return user;
    }

    /**
     * 生成唯一的 8 位数字 UID
     * 通过随机数生成并查库去重确保唯一性
     * @return String 8 位唯一 UID
     */
    private String generateUniqueUid() {
        Random random = new Random();
        String uid;
        while (true) {
            int randomNum = 10000000 + random.nextInt(90000000);
            uid = String.valueOf(randomNum);
            if (this.getOne(new LambdaQueryWrapper<User>().eq(User::getUid, uid)) == null) {
                break;
            }
        }
        return uid;
    }
}