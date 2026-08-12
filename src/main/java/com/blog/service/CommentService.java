package com.blog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.blog.entity.Comment;
import com.blog.model.dto.CommentCreateDTO;
import com.blog.model.dto.CommentDTO;

import java.util.List;

/**
 * 评论 Service 接口
 */
public interface CommentService extends IService<Comment> {

    /**
     * 新增评论
     * @param dto    评论信息
     * @param userId 当前登录用户ID（从登录态获取，前端不可伪造）
     * @return 新增后的评论
     */
    CommentDTO addComment(CommentCreateDTO dto, Long userId);

    /**
     * 获取某篇文章的评论列表
     * @param articleId 文章ID
     * @return 评论列表（按时间正序）
     */
    List<CommentDTO> getCommentsByArticleId(Long articleId);

    /**
     * 删除评论（管理员可删任意评论，普通用户仅可删自己发表的评论）
     * @param commentId 评论ID
     * @param userId    当前登录用户ID
     * @param role      当前登录用户角色（0-普通，1-管理员）
     * @return 实际删除的评论数（含子回复，供前端同步文章评论数）
     */
    int deleteComment(Long commentId, Long userId, Integer role);
}
