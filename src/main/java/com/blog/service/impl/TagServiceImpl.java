package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.blog.entity.Tag;
import com.blog.mapper.TagMapper;
import com.blog.service.TagService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 标签 Service 实现类
 */
@Service
@Transactional
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag> implements TagService {

    @Override
    public Long createTag(Tag tag) {
        // 检查标签名称是否已存在
        if (StringUtils.hasText(tag.getName())) {
            LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Tag::getName, tag.getName())
                   .isNull(Tag::getDeleteTime);
            if (this.count(wrapper) > 0) {
                throw new RuntimeException("标签名称已存在");
            }
        }
        
        tag.setCreateTime(LocalDateTime.now());
        tag.setUpdateTime(LocalDateTime.now());
        
        this.save(tag);
        return tag.getId();
    }

    @Override
    public void updateTag(Tag tag) {
        Tag existingTag = this.getById(tag.getId());
        if (existingTag == null || existingTag.getDeleteTime() != null) {
            throw new RuntimeException("标签不存在");
        }
        
        // 检查标签名称是否与其他标签重名
        if (StringUtils.hasText(tag.getName())) {
            LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Tag::getName, tag.getName())
                   .ne(Tag::getId, tag.getId())
                   .isNull(Tag::getDeleteTime);
            if (this.count(wrapper) > 0) {
                throw new RuntimeException("标签名称已存在");
            }
        }
        
        tag.setUpdateTime(LocalDateTime.now());
        this.updateById(tag);
    }

    @Override
    public void deleteTag(Long id) {
        Tag tag = this.getById(id);
        if (tag == null || tag.getDeleteTime() != null) {
            throw new RuntimeException("标签不存在");
        }
        
        // 软删除
        tag.setDeleteTime(LocalDateTime.now());
        this.updateById(tag);
    }

    @Override
    public Tag getTagDetail(Long id) {
        Tag tag = this.getById(id);
        if (tag == null || tag.getDeleteTime() != null) {
            throw new RuntimeException("标签不存在或已被删除");
        }
        return tag;
    }

    @Override
    public List<Tag> getTagList(Integer status) {
        LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            wrapper.eq(Tag::getStatus, status);
        }
        
        wrapper.isNull(Tag::getDeleteTime)
               .orderByAsc(Tag::getSortOrder, Tag::getCreateTime);
        
        return this.list(wrapper);
    }

}