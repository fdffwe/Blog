-- =============================================
-- 博客系统 - MySQL 8.0 建表脚本
-- =============================================

CREATE DATABASE IF NOT EXISTS blog_system
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE blog_system;

-- =============================================
-- 1. 用户表 (sys_user)
-- =============================================
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '用户ID，主键',
    `username`      VARCHAR(50)     NOT NULL                 COMMENT '用户名',
    `password`      VARCHAR(255)    NOT NULL                 COMMENT '密码（加密存储）',
    `nickname`      VARCHAR(50)     DEFAULT NULL             COMMENT '昵称',
    `email`         VARCHAR(100)    DEFAULT NULL             COMMENT '邮箱',
    `avatar`        VARCHAR(500)    DEFAULT NULL             COMMENT '头像URL',
    `status`        TINYINT         NOT NULL DEFAULT 1       COMMENT '状态：0-禁用，1-启用',
    `role`          TINYINT         NOT NULL DEFAULT 0       COMMENT '角色：0-普通用户，1-管理员',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';


-- =============================================
-- 2. 分类表 (category)
-- =============================================
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '分类ID，主键',
    `name`          VARCHAR(50)     NOT NULL                 COMMENT '分类名称',
    `description`   VARCHAR(200)    DEFAULT NULL             COMMENT '分类描述',
    `icon`          VARCHAR(500)    DEFAULT NULL             COMMENT '分类图标（Element Plus 图标类名）',
    `sort_order`    INT             NOT NULL DEFAULT 0       COMMENT '排序字段，值越小越靠前',
    `status`        TINYINT         NOT NULL DEFAULT 1       COMMENT '状态：0-禁用，1-启用',
    `is_deleted`    TINYINT         NOT NULL DEFAULT 0       COMMENT '逻辑删除：0-未删，1-已删',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='分类表';


-- =============================================
-- 3. 标签表 (tag)
-- =============================================
DROP TABLE IF EXISTS `tag`;
CREATE TABLE `tag` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '标签ID，主键',
    `name`          VARCHAR(50)     NOT NULL                 COMMENT '标签名称',
    `description`   VARCHAR(200)    DEFAULT NULL             COMMENT '标签描述',
    `color`         VARCHAR(20)     DEFAULT NULL             COMMENT '标签颜色（如 #409EFF）',
    `sort_order`    INT             NOT NULL DEFAULT 0       COMMENT '排序字段，值越小越靠前',
    `status`        TINYINT         NOT NULL DEFAULT 1       COMMENT '状态：0-禁用，1-启用',
    `is_deleted`    TINYINT         NOT NULL DEFAULT 0       COMMENT '逻辑删除：0-未删，1-已删',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='标签表';


-- =============================================
-- 4. 文章表 (article)
-- =============================================
DROP TABLE IF EXISTS `article`;
CREATE TABLE `article` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '文章ID，主键',
    `title`         VARCHAR(200)    NOT NULL                 COMMENT '文章标题',
    `summary`       VARCHAR(500)    DEFAULT NULL             COMMENT '文章摘要',
    `content`       LONGTEXT        DEFAULT NULL             COMMENT '文章内容（Markdown/HTML）',
    `cover_image`   VARCHAR(500)    DEFAULT NULL             COMMENT '封面图片URL',
    `author_id`     BIGINT          NOT NULL                 COMMENT '作者ID，关联 sys_user.id',
    `category_id`   BIGINT          DEFAULT NULL             COMMENT '分类ID，关联 category.id',
    `status`        TINYINT         NOT NULL DEFAULT 0       COMMENT '文章状态：0-草稿，1-已发布',
    `view_count`    INT             NOT NULL DEFAULT 0       COMMENT '浏览量',
    `like_count`    INT             NOT NULL DEFAULT 0       COMMENT '点赞数',
    `comment_count` INT             NOT NULL DEFAULT 0       COMMENT '评论数',
    `sort_order`    INT             NOT NULL DEFAULT 0       COMMENT '排序字段，值越小越靠前',
    `allow_comment` TINYINT         NOT NULL DEFAULT 1       COMMENT '是否允许评论：0-否，1-是',
    `is_top`        TINYINT         NOT NULL DEFAULT 0       COMMENT '是否置顶：0-否，1-是',
    `is_deleted`    TINYINT         NOT NULL DEFAULT 0       COMMENT '逻辑删除：0-未删，1-已删',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_author_id` (`author_id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_status_deleted` (`status`, `is_deleted`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章表';


-- =============================================
-- 5. 文章-标签关联表 (article_tag)
-- =============================================
DROP TABLE IF EXISTS `article_tag`;
CREATE TABLE `article_tag` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '关联ID，主键',
    `article_id`    BIGINT          NOT NULL                 COMMENT '文章ID，关联 article.id',
    `tag_id`        BIGINT          NOT NULL                 COMMENT '标签ID，关联 tag.id',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_article_tag` (`article_id`, `tag_id`),
    KEY `idx_tag_id` (`tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章-标签关联表';


-- =============================================
-- 6. 评论表 (comment)
-- =============================================
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment` (
    `id`                BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '评论ID，主键',
    `article_id`        BIGINT          NOT NULL                 COMMENT '文章ID，关联 article.id',
    `user_id`           BIGINT          NOT NULL                 COMMENT '评论用户ID，关联 sys_user.id',
    `parent_id`         BIGINT          DEFAULT NULL             COMMENT '父评论ID（NULL表示一级评论）',
    `reply_to_user_id`  BIGINT          DEFAULT NULL             COMMENT '被回复的用户ID',
    `content`           TEXT            NOT NULL                 COMMENT '评论内容',
    `status`            TINYINT         NOT NULL DEFAULT 1       COMMENT '状态：0-隐藏，1-正常',
    `create_time`       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_article_id` (`article_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论表';
