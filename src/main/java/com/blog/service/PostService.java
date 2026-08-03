package com.blog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.blog.entity.Post;
import com.blog.model.dto.PostDTO;
import java.util.List;

/**
 * 文章 Service 接口
 */
public interface PostService extends IService<Post> {

    /**
     * 创建文章
     * @param postDTO 文章信息
     * @return 文章ID
     */
    Long createPost(PostDTO postDTO);

    /**
     * 更新文章
     * @param postDTO 文章信息
     */
    void updatePost(PostDTO postDTO);

    /**
     * 删除文章（软删除）
     * @param id 文章ID
     */
    void deletePost(Long id);

    /**
     * 获取文章详情
     * @param id 文章ID
     * @return 文章信息
     */
    PostDTO getPostDetail(Long id);

    /**
     * 获取文章列表
     * @param page 页码
     * @param size 每页大小
     * @param status 状态筛选
     * @return 文章列表
     */
    List<PostDTO> getPostList(Integer page, Integer size, Integer status);

    /**
     * 增加文章浏览量
     * @param id 文章ID
     */
    void incrementViewCount(Long id);

}