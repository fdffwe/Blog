package com.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blog.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 评论 Mapper 接口
 */
@Mapper
public interface CommentMapper extends BaseMapper<Comment> {

    /**
     * 按文章分组统计「正常」评论（status=1）的数量
     * <p>与 getCommentsByArticleId 的过滤条件保持一致，用于实时计算文章的评论数，
     * 避免依赖 article.comment_count 冗余字段导致数字漂移。</p>
     *
     * @param articleIds 文章ID集合（非空）
     * @return 每行 { articleId, commentCount }
     */
    @Select({
            "<script>",
            "SELECT article_id AS articleId, COUNT(*) AS commentCount",
            "FROM comment",
            "WHERE article_id IN",
            "<foreach collection='articleIds' item='id' open='(' separator=',' close=')'>",
            "#{id}",
            "</foreach>",
            "AND status = 1",
            "GROUP BY article_id",
            "</script>"
    })
    List<Map<String, Object>> countByArticleIds(@Param("articleIds") List<Long> articleIds);
}
