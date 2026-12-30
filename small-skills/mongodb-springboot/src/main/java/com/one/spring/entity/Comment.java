package com.one.spring.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 文章评论实体类
 */
//@Document(collection="mongodb 对应 collection 名")
@Data
@Document(collection="comment")
//复合索引
@CompoundIndex( def = "{'nickname': 1, 'createdatetime': 1}")
public class Comment implements Serializable {
    //主键标识，自动对应mongodb的主键字段"_id"
    private String id;//主键
    //该属性对应mongodb的字段的名字，如果一致，则无需该注解
    @Field("content")
    private String content;//评论内容
    private Date publishtime;//发布日期
    //添加了一个单字段的索引
    @Indexed
    private String userid;//发布人ID

    private String name;//昵称

    private String nickName;
    private LocalDateTime createdatetime;//评论的日期时间
    private Integer likenum;//点赞数
    private Integer replynum;//回复数
    private Integer state;//状态
    private String parentid;//上级ID
    private String articleid;//文章ID
}