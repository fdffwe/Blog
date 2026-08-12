package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.blog.common.PermissionDeniedException;
import com.blog.entity.Comment;
import com.blog.entity.Post;
import com.blog.entity.User;
import com.blog.mapper.CommentMapper;
import com.blog.mapper.PostMapper;
import com.blog.model.dto.PostDTO;
import com.blog.service.PostService;
import com.blog.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 文章 Service 实现类
 */
@Service
@Transactional
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements PostService {

    /** 时间格式化（ISO 格式，前端 new Date 可直接解析） */
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private final UserService userService;
    private final CommentMapper commentMapper;

    public PostServiceImpl(UserService userService, CommentMapper commentMapper) {
        this.userService = userService;
        this.commentMapper = commentMapper;
    }

    @Override
    public Long createPost(PostDTO postDTO, Long authorId) {
        Post post = new Post();
        BeanUtils.copyProperties(postDTO, post);
        // 作者从登录态获取，前端不可伪造
        post.setAuthorId(authorId);
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setSortOrder(0);
        post.setCreateTime(LocalDateTime.now());
        post.setUpdateTime(LocalDateTime.now());

        this.save(post);
        return post.getId();
    }

    @Override
    public void updatePost(PostDTO postDTO, Long userId, Integer role) {
        Post post = this.getById(postDTO.getId());
        if (post == null) {
            throw new RuntimeException("文章不存在");
        }
        checkAuthorOrAdmin(post, userId, role);

        BeanUtils.copyProperties(postDTO, post);
        post.setUpdateTime(LocalDateTime.now());
        this.updateById(post);
    }

    @Override
    public void deletePost(Long id, Long userId, Integer role) {
        Post post = this.getById(id);
        if (post == null) {
            throw new RuntimeException("文章不存在");
        }
        checkAuthorOrAdmin(post, userId, role);

        // 软删除：显式 UPDATE（updateById 的 SET 子句会排除逻辑删除字段，removeById
        // 又因 update_time 填充字段为 null 而失败，详见 PostMapper.logicDeleteById）
        if (this.baseMapper.logicDeleteById(id) == 0) {
            throw new RuntimeException("文章不存在");
        }
    }

    /**
     * 校验操作者是否为文章作者或管理员
     */
    private void checkAuthorOrAdmin(Post post, Long userId, Integer role) {
        if (!Integer.valueOf(1).equals(role) && !post.getAuthorId().equals(userId)) {
            throw new PermissionDeniedException("无权操作该文章");
        }
    }

    @Override
    public PostDTO getPostDetail(Long id, Long userId, Integer role) {
        // @TableLogic 自动过滤已删除文章，getById 查不到已删记录
        Post post = this.getById(id);
        if (post == null) {
            throw new RuntimeException("文章不存在或已被删除");
        }

        // 草稿仅作者本人或管理员可见，其他用户无权查看
        if (post.getStatus() != null && post.getStatus() == 0) {
            if (!Integer.valueOf(1).equals(role) && !post.getAuthorId().equals(userId)) {
                throw new PermissionDeniedException("无权查看该文章");
            }
        }
        PostDTO postDTO = convertToDTO(post);
        // 评论数实时统计（status=1），不依赖可能漂移的 article.comment_count 冗余字段
        postDTO.setCommentCount(countComments(Collections.singletonList(id)).getOrDefault(id, 0));
        return postDTO;
    }

    @Override
    public IPage<PostDTO> getPostList(Integer page, Integer size, Integer status, Long authorId, Long userId, Integer role) {
        // 使用MyBatis-Plus分页查询
        Page<Post> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();

        // 作者筛选（如「我的文章」）
        if (authorId != null) {
            wrapper.eq(Post::getAuthorId, authorId);
        }

        // 状态筛选
        if (status != null) {
            wrapper.eq(Post::getStatus, status);
        }

        // 越权规则：非管理员默认只能看到已发布的公开文章；
        // 仅当「查看自己的文章」时可包含草稿（status 筛选正常生效）
        boolean isAdmin = Integer.valueOf(1).equals(role);
        boolean viewingOwn = authorId != null && authorId.equals(userId);
        if (!isAdmin && !viewingOwn) {
            wrapper.eq(Post::getStatus, 1);
        }

        // 逻辑删除由 @TableLogic 自动过滤，按置顶、排序、创建时间排序
        wrapper.orderByDesc(Post::getIsTop)
               .orderByAsc(Post::getSortOrder)
               .orderByDesc(Post::getCreateTime);

        Page<Post> postPage = this.page(pageParam, wrapper);
        List<Post> records = postPage.getRecords();
        List<PostDTO> postDTOList = new ArrayList<>();

        // 一次查出本页所有文章的评论数，避免逐条统计的 N+1 查询
        Map<Long, Integer> commentCountMap = records.isEmpty()
                ? Collections.emptyMap()
                : countComments(records.stream().map(Post::getId).collect(Collectors.toList()));

        // 转换DTO并设置关联信息
        for (Post post : records) {
            PostDTO postDTO = convertToDTO(post);
            postDTO.setCommentCount(commentCountMap.getOrDefault(post.getId(), 0));
            postDTOList.add(postDTO);
        }

        // 组装分页结果（携带 total 供前端分页）
        Page<PostDTO> resultPage = new Page<>(postPage.getCurrent(), postPage.getSize(), postPage.getTotal());
        resultPage.setRecords(postDTOList);
        return resultPage;
    }

    @Override
    public boolean recordView(Long id, HttpServletRequest request) {
        Post post = this.getById(id);
        if (post == null) {
            return false;
        }
        // 草稿不计数（作者预览草稿不应产生浏览量）
        if (post.getStatus() == null || post.getStatus() != 1) {
            return false;
        }

        // 同一会话内同一文章只计一次，防止刷新页面重复累加
        HttpSession session = request.getSession();
        @SuppressWarnings("unchecked")
        Set<Long> viewedArticleIds = (Set<Long>) session.getAttribute("viewedArticleIds");
        if (viewedArticleIds == null) {
            viewedArticleIds = new HashSet<>();
            session.setAttribute("viewedArticleIds", viewedArticleIds);
        }
        if (!viewedArticleIds.add(id)) {
            return false;
        }

        // 使用MyBatis-Plus的LambdaUpdateWrapper进行原子更新
        this.update(new LambdaUpdateWrapper<Post>()
            .eq(Post::getId, id)
            .setSql("view_count = view_count + 1"));
        return true;
    }

    /**
     * 批量统计文章的正常评论数（status=1），返回 article_id -> 数量
     */
    private Map<Long, Integer> countComments(List<Long> articleIds) {
        Map<Long, Integer> result = new HashMap<>();
        if (articleIds == null || articleIds.isEmpty()) {
            return result;
        }
        for (Map<String, Object> row : commentMapper.countByArticleIds(articleIds)) {
            Number articleId = (Number) row.get("articleId");
            Number commentCount = (Number) row.get("commentCount");
            if (articleId != null && commentCount != null) {
                result.put(articleId.longValue(), commentCount.intValue());
            }
        }
        return result;
    }

    @Override
    public Long getTotalCount() {
        // 逻辑删除由 @TableLogic 自动过滤
        return this.count();
    }

    /**
     * Post 实体转 DTO，补充时间格式化与作者昵称
     */
    private PostDTO convertToDTO(Post post) {
        PostDTO postDTO = new PostDTO();
        BeanUtils.copyProperties(post, postDTO);
        postDTO.setCreateTime(formatTime(post.getCreateTime()));
        postDTO.setUpdateTime(formatTime(post.getUpdateTime()));

        // 设置作者信息
        if (post.getAuthorId() != null) {
            User author = userService.getById(post.getAuthorId());
            if (author != null) {
                postDTO.setAuthorName(author.getNickname());
            }
        }
        return postDTO;
    }

    private String formatTime(LocalDateTime time) {
        return time != null ? time.format(TIME_FORMATTER) : null;
    }
}