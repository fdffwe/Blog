package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.blog.entity.Category;
import com.blog.mapper.CategoryMapper;
import com.blog.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 分类 Service 实现类
 */
@Service
@Transactional
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Override
    public Long createCategory(Category category) {
        // 检查分类名称是否已存在
        if (StringUtils.hasText(category.getName())) {
            LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Category::getName, category.getName())
                   .isNull(Category::getDeleteTime);
            if (this.count(wrapper) > 0) {
                throw new RuntimeException("分类名称已存在");
            }
        }
        
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        
        this.save(category);
        return category.getId();
    }

    @Override
    public void updateCategory(Category category) {
        Category existingCategory = this.getById(category.getId());
        if (existingCategory == null || existingCategory.getDeleteTime() != null) {
            throw new RuntimeException("分类不存在");
        }
        
        // 检查分类名称是否与其他分类重名
        if (StringUtils.hasText(category.getName())) {
            LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Category::getName, category.getName())
                   .ne(Category::getId, category.getId())
                   .isNull(Category::getDeleteTime);
            if (this.count(wrapper) > 0) {
                throw new RuntimeException("分类名称已存在");
            }
        }
        
        category.setUpdateTime(LocalDateTime.now());
        this.updateById(category);
    }

    @Override
    public void deleteCategory(Long id) {
        Category category = this.getById(id);
        if (category == null || category.getDeleteTime() != null) {
            throw new RuntimeException("分类不存在");
        }
        
        // 软删除
        category.setDeleteTime(LocalDateTime.now());
        this.updateById(category);
    }

    @Override
    public Category getCategoryDetail(Long id) {
        Category category = this.getById(id);
        if (category == null || category.getDeleteTime() != null) {
            throw new RuntimeException("分类不存在或已被删除");
        }
        return category;
    }

    @Override
    public List<Category> getCategoryList(Integer status) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            wrapper.eq(Category::getStatus, status);
        }
        
        wrapper.isNull(Category::getDeleteTime)
               .orderByAsc(Category::getSortOrder, Category::getCreateTime);
        
        return this.list(wrapper);
    }

}