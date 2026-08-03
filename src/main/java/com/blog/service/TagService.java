package com.blog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.blog.entity.Tag;
import java.util.List;

/**
 * 标签 Service 接口
 */
public interface TagService extends IService<Tag> {

    /**
     * 创建标签
     * @param tag 标签信息
     * @return 标签ID
     */
    Long createTag(Tag tag);

    /**
     * 更新标签
     * @param tag 标签信息
     */
    void updateTag(Tag tag);

    /**
     * 删除标签（软删除）
     * @param id 标签ID
     */
    void deleteTag(Long id);

    /**
     * 获取标签详情
     * @param id 标签ID
     * @return 标签信息
     */
    Tag getTagDetail(Long id);

    /**
     * 获取标签列表
     * @param status 状态筛选
     * @return 标签列表
     */
    List<Tag> getTagList(Integer status);

}