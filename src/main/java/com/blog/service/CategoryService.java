package com.blog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.blog.entity.Category;
import java.util.List;

/**
 * 分类 Service 接口
 */
public interface CategoryService extends IService<Category> {

    /**
     * 创建分类
     * @param category 分类信息
     * @return 分类ID
     */
    Long createCategory(Category category);

    /**
     * 更新分类
     * @param category 分类信息
     */
    void updateCategory(Category category);

    /**
     * 删除分类（软删除）
     * @param id 分类ID
     */
    void deleteCategory(Long id);

    /**
     * 获取分类详情
     * @param id 分类ID
     * @return 分类信息
     */
    Category getCategoryDetail(Long id);

    /**
     * 获取分类列表
     * @param status 状态筛选
     * @return 分类列表
     */
    List<Category> getCategoryList(Integer status);

}