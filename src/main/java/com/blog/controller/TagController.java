package com.blog.controller;

import com.blog.common.RequireAdmin;
import com.blog.common.Result;
import com.blog.entity.Tag;
import com.blog.service.TagService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 标签 Controller
 */
@RestController
@RequestMapping("/tag")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    /**
     * 创建标签
     * POST /tag
     */
    @PostMapping
    @RequireAdmin
    public Result<Long> createTag(@Valid @RequestBody Tag tag) {
        Long tagId = tagService.createTag(tag);
        return Result.success(tagId);
    }

    /**
     * 更新标签
     * PUT /tag
     */
    @PutMapping
    @RequireAdmin
    public Result<Void> updateTag(@Valid @RequestBody Tag tag) {
        tagService.updateTag(tag);
        return Result.success();
    }

    /**
     * 删除标签
     * DELETE /tag/{id}
     */
    @DeleteMapping("/{id}")
    @RequireAdmin
    public Result<Void> deleteTag(@PathVariable Long id) {
        tagService.deleteTag(id);
        return Result.success();
    }

    /**
     * 获取标签详情
     * GET /tag/{id}
     */
    @GetMapping("/{id}")
    public Result<Tag> getTagDetail(@PathVariable Long id) {
        Tag tag = tagService.getTagDetail(id);
        return Result.success(tag);
    }

    /**
     * 获取标签列表
     * GET /tag/list?status=1
     */
    @GetMapping("/list")
    public Result<List<Tag>> getTagList(@RequestParam(required = false) Integer status) {
        List<Tag> tagList = tagService.getTagList(status);
        return Result.success(tagList);
    }

}