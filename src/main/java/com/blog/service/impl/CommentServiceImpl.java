package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.blog.common.PermissionDeniedException;
import com.blog.entity.Comment;
import com.blog.entity.Post;
import com.blog.entity.User;
import com.blog.mapper.CommentMapper;
import com.blog.mapper.PostMapper;
import com.blog.model.dto.CommentCreateDTO;
import com.blog.model.dto.CommentDTO;
import com.blog.service.CommentService;
import com.blog.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 评论 Service 实现类
 */
@Service
@Transactional
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    /** 时间格式化（ISO 格式，前端 new Date 可直接解析） */
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private final UserService userService;
    private final PostMapper postMapper;

    public CommentServiceImpl(UserService userService, PostMapper postMapper) {
        this.userService = userService;
        this.postMapper = postMapper;
    }

    @Override
    public CommentDTO addComment(CommentCreateDTO dto, Long userId) {
        // 校验文章存在且已发布且允许评论（selectById 会被逻辑删除自动过滤）
        Post post = postMapper.selectById(dto.getArticleId());
        if (post == null) {
            throw new RuntimeException("文章不存在");
        }
        if (post.getStatus() == null || post.getStatus() != 1) {
            throw new RuntimeException("文章未发布，暂不能评论");
        }
        if (post.getAllowComment() != null && post.getAllowComment() == 0) {
            throw new RuntimeException("该文章已关闭评论");
        }

        Comment comment = new Comment();
        comment.setArticleId(dto.getArticleId());
        comment.setUserId(userId);
        comment.setParentId(dto.getParentId());
        comment.setReplyToUserId(dto.getReplyToUserId());
        comment.setContent(dto.getContent());
        comment.setStatus(1);
        comment.setCreateTime(LocalDateTime.now());
        comment.setUpdateTime(LocalDateTime.now());
        this.save(comment);

        // 同步累加文章评论数
        postMapper.update(null, new LambdaUpdateWrapper<Post>()
                .eq(Post::getId, dto.getArticleId())
                .setSql("comment_count = comment_count + 1"));

        // 构造 DTO 返回（含评论人昵称）
        Map<Long, User> userMap = new HashMap<>();
        collectUser(userMap, comment.getUserId());
        collectUser(userMap, comment.getReplyToUserId());
        return convertToDTO(comment, userMap);
    }

    @Override
    public List<CommentDTO> getCommentsByArticleId(Long articleId) {
        List<Comment> comments = this.list(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getArticleId, articleId)
                .eq(Comment::getStatus, 1)
                .orderByAsc(Comment::getCreateTime)
                .orderByAsc(Comment::getId));

        // 一次性取出所有涉及用户，避免逐条查库（N+1）
        Map<Long, User> userMap = new HashMap<>();
        for (Comment comment : comments) {
            collectUser(userMap, comment.getUserId());
            collectUser(userMap, comment.getReplyToUserId());
        }

        List<CommentDTO> dtoList = new ArrayList<>();
        for (Comment comment : comments) {
            dtoList.add(convertToDTO(comment, userMap));
        }
        return dtoList;
    }

    @Override
    public int deleteComment(Long commentId, Long userId, Integer role) {
        Comment comment = this.getById(commentId);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }

        // 权限校验：管理员可删任意评论，普通用户仅可删自己的评论
        if (!Integer.valueOf(1).equals(role) && !comment.getUserId().equals(userId)) {
            throw new PermissionDeniedException("无权删除该评论");
        }

        // 删除目标评论及其所有子回复（parent_id 指向该评论的），避免留下孤儿回复
        List<Comment> toDelete = new ArrayList<>();
        toDelete.add(comment);
        toDelete.addAll(this.list(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getParentId, commentId)));

        this.removeByIds(toDelete.stream().map(Comment::getId).collect(Collectors.toList()));

        // 同步扣减文章评论数（GREATEST 兜底防止出现负数）
        postMapper.update(null, new LambdaUpdateWrapper<Post>()
                .eq(Post::getId, comment.getArticleId())
                .setSql("comment_count = GREATEST(comment_count - " + toDelete.size() + ", 0)"));

        return toDelete.size();
    }

    private void collectUser(Map<Long, User> userMap, Long userId) {
        if (userId != null && !userMap.containsKey(userId)) {
            User user = userService.getById(userId);
            if (user != null) {
                userMap.put(userId, user);
            }
        }
    }

    /**
     * 评论实体转 DTO（带预取的用户 Map，避免 N+1）
     */
    private CommentDTO convertToDTO(Comment comment, Map<Long, User> userMap) {
        CommentDTO dto = new CommentDTO();
        BeanUtils.copyProperties(comment, dto);
        dto.setCreateTime(formatTime(comment.getCreateTime()));

        User author = userMap.get(comment.getUserId());
        if (author != null) {
            dto.setAuthorName(author.getNickname());
        }
        if (comment.getReplyToUserId() != null) {
            User replyUser = userMap.get(comment.getReplyToUserId());
            if (replyUser != null) {
                dto.setReplyToUserName(replyUser.getNickname());
            }
        }
        return dto;
    }

    private String formatTime(LocalDateTime time) {
        return time != null ? time.format(TIME_FORMATTER) : null;
    }
}
