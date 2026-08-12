package com.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blog.entity.Post;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 文章 Mapper 接口
 */
@Mapper
public interface PostMapper extends BaseMapper<Post> {

    /**
     * 增加文章浏览量
     * @param id 文章ID
     */
    @Update("UPDATE article SET view_count = view_count + 1 WHERE id = #{id} AND is_deleted = 0")
    void incrementViewsCount(@Param("id") Long id);

    /**
     * 逻辑删除（软删除）
     * <p>不用 MP 的 updateById（SET 子句会排除逻辑删除字段）或 removeById
     * （update_time 填充字段为 null 会报 NOT NULL），这里显式写 SQL。</p>
     * @param id 文章ID
     * @return 受影响行数，0 表示文章不存在或已删除
     */
    @Update("UPDATE article SET is_deleted = 1, update_time = NOW() WHERE id = #{id} AND is_deleted = 0")
    int logicDeleteById(@Param("id") Long id);
}