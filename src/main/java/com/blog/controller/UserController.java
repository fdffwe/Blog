package com.blog.controller;

import com.blog.common.Result;
import com.blog.entity.User;
import com.blog.model.dto.LoginDTO;
import com.blog.model.dto.ProfileDTO;
import com.blog.model.dto.RegisterDTO;
import com.blog.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户 Controller
 */
@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 用户注册
     * POST /user/register
     */
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO registerDTO) {
        userService.register(
                registerDTO.getUsername(),
                registerDTO.getPassword(),
                registerDTO.getNickname()
        );
        return Result.success();
    }

    /**
     * 用户登录
     * POST /user/login
     */
    @PostMapping("/login")
    public Result<Object> login(@Valid @RequestBody LoginDTO loginDTO) {
        var loginResult = userService.login(loginDTO);
        return Result.success(loginResult);
    }

    /**
     * 获取当前登录用户信息
     * GET /user/info
     */
    @GetMapping("/info")
    public Result<User> getUserInfo(@RequestAttribute("userId") Long userId) {
        return Result.success(userService.getUserInfo(userId));
    }

    /**
     * 退出登录（无状态 JWT，前端清除 token 即可）
     * POST /user/logout
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }

    /**
     * 修改个人资料
     * PUT /user/profile
     */
    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestAttribute("userId") Long userId,
                                      @RequestBody ProfileDTO profileDTO) {
        userService.updateProfile(
                userId,
                profileDTO.getNickname(),
                profileDTO.getOldPassword(),
                profileDTO.getNewPassword()
        );
        return Result.success();
    }

}
