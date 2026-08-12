package com.blog.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.blog.entity.Post;
import com.blog.model.dto.PostDTO;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
 * 文章 Service 接口
 */
public interface PostService extends IService<Post> {

    /**
     * 创建文章
     * @param postDTO 文章信息
     * @param authorId 作者ID（从登录态获取）
     * @return 文章ID
     */
    Long createPost(PostDTO postDTO, Long authorId);

    /**
     * 更新文章
     * @param postDTO 文章信息
     * @param userId 当前用户ID
     * @param role 当前用户角色（1-管理员）
     */
    void updatePost(PostDTO postDTO, Long userId, Integer role);

    /**
     * 删除文章（软删除）
     * @param id 文章ID
     * @param userId 当前用户ID
     * @param role 当前用户角色（1-管理员）
     */
    void deletePost(Long id, Long userId, Integer role);

    /**
     * 获取文章详情
     * @param id     文章ID
     * @param userId 当前用户ID
     * @param role   当前用户角色（1-管理员）
     * @return 文章信息
     */
    PostDTO getPostDetail(Long id, Long userId, Integer role);

    /**
     * 获取文章列表（分页）
     * <p>越权规则：非管理员默认只能看到「已发布」的公开文章；
     * 仅在查看自己的文章（authorId == userId）时才可见草稿。</p>
     * @param page     页码
     * @param size     每页大小
     * @param status   状态筛选（可选）
     * @param authorId 作者筛选（可选，如「我的文章」）
     * @param userId   当前用户ID
     * @param role     当前用户角色（1-管理员）
     * @return 分页文章列表（含 total）
     */
    IPage<PostDTO> getPostList(Integer page, Integer size, Integer status, Long authorId, Long userId, Integer role);

    /**
     * 记录文章浏览量（仅已发布文章，且同一会话内同一文章只计一次）
     * <p>每次真实打开一篇已发布文章计 +1；刷新页面、作者预览草稿不会虚增。
     * 该方案不区分作者/管理员，保证开发环境单人使用时数字也会正常增长。</p>
     * @param id      文章ID
     * @param request 当前请求（用于按会话去重）
     * @return 是否计入了本次浏览；调用方据此将详情页展示值同步 +1
     */
    boolean recordView(Long id, HttpServletRequest request);

    /**
     * 获取文章总数（未删除的）
     * @return 文章总数
     */
    Long getTotalCount();

}