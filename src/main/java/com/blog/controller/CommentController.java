package com.blog.controller;

import com.blog.common.Result;
import com.blog.model.dto.CommentCreateDTO;
import com.blog.model.dto.CommentDTO;
import com.blog.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评论 Controller
 * <p>后端路由 /comments 对应前端请求 /api/comments（vite 代理剥掉 /api 前缀）。</p>
 */
@RestController
@RequestMapping("/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    /**
     * 新增评论
     * POST /comments （前端 POST /api/comments）
     */
    @PostMapping
    public Result<CommentDTO> addComment(@Valid @RequestBody CommentCreateDTO dto,
                                         @RequestAttribute("userId") Long userId) {
        return Result.success(commentService.addComment(dto, userId));
    }

    /**
     * 获取某文章的评论列表
     * GET /comments/article/{articleId} （前端 GET /api/comments/article/{articleId}）
     */
    @GetMapping("/article/{articleId}")
    public Result<List<CommentDTO>> getCommentsByArticleId(@PathVariable Long articleId) {
        return Result.success(commentService.getCommentsByArticleId(articleId));
    }

    /**
     * 删除评论（管理员可删任意评论，普通用户仅可删自己发表的评论）
     * DELETE /comments/{id} （前端 DELETE /api/comments/{id}）
     */
    @DeleteMapping("/{id}")
    public Result<Integer> deleteComment(@PathVariable Long id,
                                         @RequestAttribute("userId") Long userId,
                                         @RequestAttribute("role") Integer role) {
        int deletedCount = commentService.deleteComment(id, userId, role);
        return Result.success(deletedCount);
    }
}
