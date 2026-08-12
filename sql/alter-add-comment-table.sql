-- =============================================
-- 博客系统 - 评论表迁移脚本（幂等）
-- =============================================
-- 说明：
--   1. 全量脚本 sql/schema.sql 中【已包含】评论表 DDL（DROP + CREATE）。
--      本脚本用于「已有数据库但没有 comment 表」的存量库增量升级，
--      使用 CREATE TABLE IF NOT EXISTS，重复执行不会报错。
--   2. 主键字段名为 id（与 sys_user/category/tag/article 一致），
--      业务语义即“评论ID（comment_id）”，实体用 MyBatis-Plus @TableId 映射。
--   3. 评论测试数据见 sql/test-data.sql 末尾的 comment 段。
-- =============================================

USE blog_system;

CREATE TABLE IF NOT EXISTS `comment` (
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
