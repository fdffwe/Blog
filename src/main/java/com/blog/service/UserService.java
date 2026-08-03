package com.blog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.blog.entity.User;
import com.blog.model.dto.LoginDTO;

import java.util.Map;

/**
 * 用户 Service 接口
 */
public interface UserService extends IService<User> {

    /**
     * 用户注册
     * @param username 用户名
     * @param password 密码（明文）
     * @param nickname 昵称
     */
    void register(String username, String password, String nickname);

    /**
     * 用户登录
     * @param loginDTO 登录信息
     * @return 登录结果（包含token等信息）
     */
    Map<String, Object> login(LoginDTO loginDTO);

}
