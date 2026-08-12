package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.blog.common.JwtUtil;
import com.blog.entity.User;
import com.blog.mapper.UserMapper;
import com.blog.model.dto.LoginDTO;
import com.blog.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户 Service 实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final JwtUtil jwtUtil;

    public UserServiceImpl(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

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

    @Override
    public Map<String, Object> login(LoginDTO loginDTO) {
        // 1. 根据用户名查询用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, loginDTO.getUsername());
        User user = this.getOne(wrapper);
        
        // 2. 检查用户是否存在
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 3. 检查用户状态
        if (user.getStatus() == 0) {
            throw new RuntimeException("账户已被禁用");
        }
        
        // 4. 验证密码
        String encryptedPassword = DigestUtils.md5DigestAsHex(loginDTO.getPassword().getBytes(StandardCharsets.UTF_8));
        if (!user.getPassword().equals(encryptedPassword)) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 5. 生成JWT token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        // 6. 构建返回结果（userInfo 脱敏，不返回密码）
        user.setPassword(null);
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", user);

        return result;
    }

    @Override
    public User getUserInfo(Long userId) {
        User user = this.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        // 脱敏，不返回密码
        user.setPassword(null);
        return user;
    }

    @Override
    public void updateProfile(Long userId, String nickname, String oldPassword, String newPassword) {
        User user = this.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 修改昵称
        if (StringUtils.hasText(nickname)) {
            user.setNickname(nickname);
        }

        // 修改密码：需校验原密码
        if (StringUtils.hasText(newPassword)) {
            if (!StringUtils.hasText(oldPassword)) {
                throw new RuntimeException("请输入原密码");
            }
            String encryptedOld = DigestUtils.md5DigestAsHex(oldPassword.getBytes(StandardCharsets.UTF_8));
            if (!user.getPassword().equals(encryptedOld)) {
                throw new RuntimeException("原密码错误");
            }
            user.setPassword(DigestUtils.md5DigestAsHex(newPassword.getBytes(StandardCharsets.UTF_8)));
        }

        this.updateById(user);
    }

}
