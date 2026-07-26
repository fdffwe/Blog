package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.blog.entity.User;
import com.blog.mapper.UserMapper;
import com.blog.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

/**
 * 用户 Service 实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public void register(String username, String password, String nickname) {
        // 1. 检查用户名是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User existingUser = this.getOne(wrapper);
        if (existingUser != null) {
            throw new RuntimeException("用户名已被占用");
        }

        // 2. 构建用户对象
        User user = new User();
        user.setUsername(username);
        // 3. MD5 加密密码
        user.setPassword(DigestUtils.md5DigestAsHex(password.getBytes(StandardCharsets.UTF_8)));
        user.setNickname(nickname);
        // 4. 设置默认角色为普通用户
        user.setRole(0);
        // 5. 默认启用状态
        user.setStatus(1);

        // 6. 保存用户
        this.save(user);
    }

}
