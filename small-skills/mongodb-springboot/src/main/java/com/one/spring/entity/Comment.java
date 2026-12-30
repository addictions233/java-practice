package com.one.spring.entity;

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
@Document(collection="comment")
//复合索引
@CompoundIndex( def = "{'nickname': 1, 'createdatetime': 1}")
public class Comment implements Serializable {
    /**
     * 主键标识，自动对应mongodb的主键字段"_id"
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
    private String parentid;

    /**
     * 文章ID
     */
    private String articleid;
}