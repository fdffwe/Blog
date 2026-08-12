package com.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blog.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 分类 Mapper 接口
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

    /**
     * 逻辑删除（软删除）
     * <p>不用 MP 的 updateById（SET 子句会排除逻辑删除字段）或 removeById
     * （update_time 填充字段为 null 会报 NOT NULL），这里显式写 SQL。</p>
     * @param id 分类ID
     * @return 受影响行数，0 表示分类不存在或已删除
     */
    @Update("UPDATE category SET is_deleted = 1, update_time = NOW() WHERE id = #{id} AND is_deleted = 0")
    int logicDeleteById(@Param("id") Long id);
}
