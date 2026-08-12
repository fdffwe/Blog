package com.blog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评论实体类 - 对应数据库 comment 表
 * <p>主键字段名为 id（业务语义即评论ID），与项目内其他表保持一致。</p>
 */
@Data
@TableName("comment")
public class Comment {

    /** 评论ID（主键） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 文章ID，关联 article.id */
    @TableField("article_id")
    private Long articleId;

    /** 评论用户ID，关联 sys_user.id */
    @TableField("user_id")
    private Long userId;

    /** 父评论ID（NULL 表示一级评论） */
    @TableField("parent_id")
    private Long parentId;

    /** 被回复的用户ID */
    @TableField("reply_to_user_id")
    private Long replyToUserId;

    /** 评论内容 */
    private String content;

    /** 状态：0-隐藏，1-正常 */
    private Integer status;

    /** 创建时间 */
    @TableField(value = "create_time", fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(value = "update_time", fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 评论用户昵称（非数据库字段，查询时填充） */
    @TableField(exist = false)
    private String authorName;

    /** 被回复用户昵称（非数据库字段，查询时填充） */
    @TableField(exist = false)
    private String replyToUserName;
}
