package com.one.mongo.spring.entity;

import lombok.Data;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 文章评论实体类
 * @author one
 */
//@Document(collection="mongodb 对应 collection 名")
@Data
@Document(collection="comment") // 显式指定集合名，避免类名重构导致集合名变化
@CompoundIndex( def = "{'nickname': 1, 'createdatetime': 1}") //复合索引
public class Comment implements Serializable {
    /**
     * 主键标识，自动对应mongodb的主键字段"_id"
     * 业务层用 String 接收，底层自动映射为 ObjectId（最通用）
     */
    private String id;

    /**
     * 评论内容
     */
    @Field("content") // 该属性对应mongodb的字段的名字，如果一致，则无需该注解
    private String content;

    /**
     * 发布日期
     */
    private Date publishtime;

    /**
     * 发布人ID
     */
    @Indexed // 添加了一个单字段的索引
    private String userid;

    /**
     * 昵称
     */
    private String name;

    private String nickname;

    /**
     * 评论的日期时间
     * 底层 BSON Date 永远存 UTC 时间戳，Java 实体推荐用 Instant 或 LocalDateTime（UTC 存储）（无时区歧义），避免不同服务器时区引发混乱
     */
    private LocalDateTime createdatetime;

    /**
     * 点赞数
     */
    private Integer likenum;

    /**
     * 回复数
     */
    private Integer replynum;

    /**
     * 状态
     */
    private Integer state;

    /**
     * 上级ID
     */
    private String parentId;

    /**
     * 文章ID
     */
    private String articleid;
}