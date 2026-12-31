package com.one.mongo.spring.repository;

import com.one.mongo.spring.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 直接继承 MongoRepository类来操作文档: 适合简单 CRUD 与固定查询
 * @author one
 */
@Repository("commentRepository")
public interface CommentRepository extends MongoRepository<Comment,String> {

    /**
     * 方法名会直接映射成 Mongo 查询条件: 最适合简单等值/范围过滤
     * @param parentId parentId
     * @param pageable pageable
     * @return 查询结果
     */
    Page<Comment> findCommentsByParentId(String parentId, Pageable pageable);

    /**
     * 使用 @Query 注解（最接近“手写查询串”）
     * @param state state
     * @param replynum replynum
     * @return 查询结果
     */
    @Query(value = "{ 'state': ?0, 'replynum': { $gte: ?1 } }", fields = "{ 'name': 'aaa', 'articleid': 'bbb' }")
    List<Comment> findActiveComments(Integer state, Integer replynum);

}
