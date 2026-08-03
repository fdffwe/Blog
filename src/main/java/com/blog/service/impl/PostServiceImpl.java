package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.blog.entity.Post;
import com.blog.entity.User;
import com.blog.mapper.PostMapper;
import com.blog.model.dto.PostDTO;
import com.blog.service.PostService;
import com.blog.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 文章 Service 实现类
 */
@Service
@Transactional
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements PostService {

    private final UserService userService;

    public PostServiceImpl(UserService userService) {
        this.userService = userService;
    }

    @Override
    public Long createPost(PostDTO postDTO) {
        Post post = new Post();
        BeanUtils.copyProperties(postDTO, post);
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setCreateTime(LocalDateTime.now());
        post.setUpdateTime(LocalDateTime.now());
        
        this.save(post);
        return post.getId();
    }

    @Override
    public void updatePost(PostDTO postDTO) {
        Post post = this.getById(postDTO.getId());
        if (post == null) {
            throw new RuntimeException("文章不存在");
        }
        
        BeanUtils.copyProperties(postDTO, post);
        post.setUpdateTime(LocalDateTime.now());
        this.updateById(post);
    }

    @Override
    public void deletePost(Long id) {
        Post post = this.getById(id);
        if (post == null) {
            throw new RuntimeException("文章不存在");
        }
        
        // 软删除
        post.setDeleteTime(LocalDateTime.now());
        this.updateById(post);
    }

    @Override
    public PostDTO getPostDetail(Long id) {
        Post post = this.getById(id);
        if (post == null || post.getDeleteTime() != null) {
            throw new RuntimeException("文章不存在或已被删除");
        }
        
        PostDTO postDTO = new PostDTO();
        BeanUtils.copyProperties(post, postDTO);
        
        // 设置作者信息
        if (post.getAuthorId() != null) {
            User author = userService.getById(post.getAuthorId());
            if (author != null) {
                postDTO.setAuthorName(author.getNickname());
            }
        }
        
        return postDTO;
    }

    @Override
    public List<PostDTO> getPostList(Integer page, Integer size, Integer status) {
        Page<Post> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            wrapper.eq(Post::getStatus, status);
        }
        
        wrapper.isNull(Post::getDeleteTime)
               .orderByDesc(Post::getIsTop, Post::getCreateTime);
        
        Page<Post> postPage = this.page(pageParam, wrapper);
        List<PostDTO> postDTOList = new ArrayList<>();
        
        for (Post post : postPage.getRecords()) {
            PostDTO postDTO = new PostDTO();
            BeanUtils.copyProperties(post, postDTO);
            postDTOList.add(postDTO);
        }
        
        return postDTOList;
    }

    @Override
    public void incrementViewCount(Long id) {
        Post post = this.getById(id);
        if (post != null && post.getDeleteTime() == null) {
            post.setViewCount(post.getViewCount() + 1);
            this.updateById(post);
        }
    }

}