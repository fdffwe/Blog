package com.blog.controller;

import com.blog.common.Result;
import com.blog.model.dto.LoginDTO;
import com.blog.model.dto.RegisterDTO;
import com.blog.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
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

}
