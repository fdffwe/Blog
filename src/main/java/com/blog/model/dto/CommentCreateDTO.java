package com.blog.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增评论 DTO（入参）
 */
@Data
public class CommentCreateDTO {

    /** 文章ID */
    @NotNull(message = "文章ID不能为空")
    private Long articleId;

    /** 评论内容 */
    @NotBlank(message = "评论内容不能为空")
    @Size(max = 500, message = "评论内容不能超过500个字符")
    private String content;

    /** 父评论ID（回复时传，一级评论不传） */
    private Long parentId;

    /** 被回复的用户ID（回复时传） */
    private Long replyToUserId;
}
