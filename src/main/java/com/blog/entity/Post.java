package com.blog.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 文章实体类 - 对应数据库article表
 */
@Data
@TableName("article")
public class Post {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 文章标题
     */
    private String title;
    
    /**
     * 文章内容
     */
    private String content;
    
    /**
     * 文章摘要
     */
    private String summary;
    
    /**
     * 封面图片
     */
    private String coverImage;
    
    /**
     * 作者ID
     */
    private Long authorId;
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 浏览量 - 对应数据库view_count字段
     */
    @TableField("view_count")
    private Integer viewCount;
    
    /**
     * 点赞数 - 对应数据库like_count字段
     */
    @TableField("like_count")
    private Integer likeCount;
    
    /**
     * 评论数 - 对应数据库comment_count字段
     */
    @TableField("comment_count")
    private Integer commentCount;
    
    /**
     * 排序 - 对应数据库sort_order字段
     */
    @TableField("sort_order")
    private Integer sortOrder;
    
    /**
     * 状态：0-草稿，1-已发布 - 对应数据库status字段
     */
    private Integer status;
    
    /**
     * 是否置顶：0-否，1-是 - 对应数据库is_top字段
     */
    @TableField("is_top")
    private Integer isTop;
    
    /**
     * 是否允许评论：0-否，1-是 - 对应数据库allow_comment字段
     */
    @TableField("allow_comment")
    private Integer allowComment;
    
    /**
     * 创建时间 - 对应数据库create_time字段
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * 更新时间 - 对应数据库update_time字段
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    /**
     * 逻辑删除标记：0-未删，1-已删
     */
    @TableField("is_deleted")
    private Integer isDeleted;
    
    /*
     * 以下为扩展属性，不在article表中存在，需要添加@TableField(exist = false)注解
     * 这些属性通常用于业务逻辑层，在查询时通过JOIN或其他方式填充
     */
    
    /**
     * 作者姓名（非数据库字段，通过JOIN查询获取）
     */
    @TableField(exist = false)
    private String authorName;
    
    /**
     * 分类名称（非数据库字段，通过JOIN查询获取）
     */
    @TableField(exist = false)
    private String categoryName;
    
    /**
     * 分类信息对象（非数据库字段，可能包含更多分类详情）
     */
    @TableField(exist = false)
    private Object categoryInfo;
    
    /**
     * 标签列表（非数据库字段，文章与标签是多对多关系）
     */
    @TableField(exist = false)
    private List<Object> tagList;
    
    /**
     * 格式化后的创建时间字符串（非数据库字段，用于前端显示）
     */
    @TableField(exist = false)
    private String formattedCreateTime;
    
    /**
     * 格式化后的更新时间字符串（非数据库字段，用于前端显示）
     */
    @TableField(exist = false)
    private String formattedUpdateTime;
    
    /**
     * 文章摘要截取（非数据库字段，用于列表显示）
     */
    @TableField(exist = false)
    private String shortSummary;
    
    /**
     * 是否热门文章（非数据库字段，根据浏览量等业务规则计算）
     */
    @TableField(exist = false)
    private Boolean isHot;
    
    /**
     * SEO相关字段 - 页面标题（非数据库字段）
     */
    @TableField(exist = false)
    private String metaTitle;
    
    /**
     * SEO相关字段 - 页面描述（非数据库字段）
     */
    @TableField(exist = false)
    private String metaDescription;
    
    /**
     * SEO相关字段 - 关键词（非数据库字段）
     */
    @TableField(exist = false)
    private String metaKeywords;
}