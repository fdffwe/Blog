package com.blog.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blog.common.Result;
import com.blog.model.dto.PostDTO;
import com.blog.service.PostService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 文章 Controller
 */
@RestController
@RequestMapping("/post")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    /**
     * 创建文章
     * POST /post
     */
    @PostMapping
    public Result<Long> createPost(@Valid @RequestBody PostDTO postDTO,
                                   @RequestAttribute("userId") Long userId) {
        Long postId = postService.createPost(postDTO, userId);
        return Result.success(postId);
    }

    /**
     * 更新文章
     * PUT /post
     */
    @PutMapping
    public Result<Void> updatePost(@Valid @RequestBody PostDTO postDTO,
                                   @RequestAttribute("userId") Long userId,
                                   @RequestAttribute("role") Integer role) {
        postService.updatePost(postDTO, userId, role);
        return Result.success();
    }

    /**
     * 删除文章
     * DELETE /post/{id}
     */
    @DeleteMapping("/{id}")
    public Result<Void> deletePost(@PathVariable Long id,
                                   @RequestAttribute("userId") Long userId,
                                   @RequestAttribute("role") Integer role) {
        postService.deletePost(id, userId, role);
        return Result.success();
    }

    /**
     * 获取文章详情
     * GET /post/{id}
     */
    @GetMapping("/{id}")
    public Result<PostDTO> getPostDetail(@PathVariable Long id,
                                         @RequestAttribute("userId") Long userId,
                                         @RequestAttribute("role") Integer role,
                                         HttpServletRequest request) {
        PostDTO postDTO = postService.getPostDetail(id, userId, role);
        // 记录浏览量（已发布文章按会话去重）；计入本次浏览则展示值同步 +1
        if (postService.recordView(id, request) && postDTO.getViewCount() != null) {
            postDTO.setViewCount(postDTO.getViewCount() + 1);
        }
        return Result.success(postDTO);
    }

    /**
     * 获取文章列表（分页）
     * GET /post/list?page=1&size=10&status=1&authorId=2
     */
    @GetMapping("/list")
    public Result<IPage<PostDTO>> getPostList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long authorId,
            @RequestAttribute("userId") Long userId,
            @RequestAttribute("role") Integer role) {
        IPage<PostDTO> postPage = postService.getPostList(page, size, status, authorId, userId, role);
        return Result.success(postPage);
    }

}