package com.blog.model.dto;

import lombok.Data;

/**
 * 个人资料修改请求 DTO
 */
@Data
public class ProfileDTO {

    /** 昵称（选填） */
    private String nickname;

    /** 原密码（修改密码时必填） */
    private String oldPassword;

    /** 新密码（选填，为空则不修改密码） */
    private String newPassword;

}
