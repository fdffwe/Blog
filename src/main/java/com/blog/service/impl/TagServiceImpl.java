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
        // 检查标签名称是否已存在（逻辑删除由 @TableLogic 自动过滤）
        if (StringUtils.hasText(tag.getName())) {
            LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Tag::getName, tag.getName());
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
        if (existingTag == null || existingTag.getIsDeleted() == 1) {
            throw new RuntimeException("标签不存在");
        }

        // 检查标签名称是否与其他标签重名（逻辑删除由 @TableLogic 自动过滤）
        if (StringUtils.hasText(tag.getName())) {
            LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Tag::getName, tag.getName())
                   .ne(Tag::getId, tag.getId());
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
        if (tag == null || tag.getIsDeleted() == 1) {
            throw new RuntimeException("标签不存在");
        }

        // 软删除：显式 UPDATE（updateById 的 SET 子句会排除逻辑删除字段，removeById
        // 又因 update_time 填充字段为 null 而失败，详见 TagMapper.logicDeleteById）
        if (this.baseMapper.logicDeleteById(id) == 0) {
            throw new RuntimeException("标签不存在");
        }
    }

    @Override
    public Tag getTagDetail(Long id) {
        Tag tag = this.getById(id);
        if (tag == null || tag.getIsDeleted() == 1) {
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
        
        // 逻辑删除由 @TableLogic 自动过滤
        wrapper.orderByAsc(Tag::getSortOrder, Tag::getCreateTime);
        
        return this.list(wrapper);
    }

}