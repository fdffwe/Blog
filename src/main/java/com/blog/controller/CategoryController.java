package com.blog.controller;

import com.blog.common.RequireAdmin;
import com.blog.common.Result;
import com.blog.entity.Category;
import com.blog.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 分类 Controller
 */
@RestController
@RequestMapping("/category")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * 创建分类
     * POST /category
     */
    @PostMapping
    @RequireAdmin
    public Result<Long> createCategory(@Valid @RequestBody Category category) {
        Long categoryId = categoryService.createCategory(category);
        return Result.success(categoryId);
    }

    /**
     * 更新分类
     * PUT /category
     */
    @PutMapping
    @RequireAdmin
    public Result<Void> updateCategory(@Valid @RequestBody Category category) {
        categoryService.updateCategory(category);
        return Result.success();
    }

    /**
     * 删除分类
     * DELETE /category/{id}
     */
    @DeleteMapping("/{id}")
    @RequireAdmin
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return Result.success();
    }

    /**
     * 获取分类详情
     * GET /category/{id}
     */
    @GetMapping("/{id}")
    public Result<Category> getCategoryDetail(@PathVariable Long id) {
        Category category = categoryService.getCategoryDetail(id);
        return Result.success(category);
    }

    /**
     * 获取分类列表
     * GET /category/list?status=1
     */
    @GetMapping("/list")
    public Result<List<Category>> getCategoryList(@RequestParam(required = false) Integer status) {
        List<Category> categoryList = categoryService.getCategoryList(status);
        return Result.success(categoryList);
    }

}