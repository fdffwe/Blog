package com.blog.model.dto;

import lombok.Data;

/**
 * 评论 DTO（输出给前端）
 */
@Data
public class CommentDTO {

    /** 评论ID */
    private Long id;

    /** 文章ID */
    private Long articleId;

    /** 评论用户ID */
    private Long userId;

    /** 父评论ID（NULL 表示一级评论） */
    private Long parentId;

    /** 被回复的用户ID */
    private Long replyToUserId;

    /** 评论内容 */
    private String content;

    /** 评论用户昵称 */
    private String authorName;

    /** 被回复用户昵称 */
    private String replyToUserName;

    /** 创建时间（ISO 格式字符串，前端 new Date 可直接解析） */
    private String createTime;
}
