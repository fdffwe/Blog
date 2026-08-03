package com.blog.controller;

import com.blog.common.Result;
import com.blog.model.dto.PostDTO;
import com.blog.service.PostService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public Result<Long> createPost(@Valid @RequestBody PostDTO postDTO) {
        Long postId = postService.createPost(postDTO);
        return Result.success(postId);
    }

    /**
     * 更新文章
     * PUT /post
     */
    @PutMapping
    public Result<Void> updatePost(@Valid @RequestBody PostDTO postDTO) {
        postService.updatePost(postDTO);
        return Result.success();
    }

    /**
     * 删除文章
     * DELETE /post/{id}
     */
    @DeleteMapping("/{id}")
    public Result<Void> deletePost(@PathVariable Long id) {
        postService.deletePost(id);
        return Result.success();
    }

    /**
     * 获取文章详情
     * GET /post/{id}
     */
    @GetMapping("/{id}")
    public Result<PostDTO> getPostDetail(@PathVariable Long id) {
        PostDTO postDTO = postService.getPostDetail(id);
        // 增加浏览量
        postService.incrementViewCount(id);
        return Result.success(postDTO);
    }

    /**
     * 获取文章列表
     * GET /post/list?page=1&size=10&status=1
     */
    @GetMapping("/list")
    public Result<List<PostDTO>> getPostList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        List<PostDTO> postList = postService.getPostList(page, size, status);
        return Result.success(postList);
    }

}