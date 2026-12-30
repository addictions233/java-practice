package com.one.spring.dao;

import com.one.spring.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * 直接继承 MongoRepository 类
 */
public interface CommentRepository extends MongoRepository<Comment,String > {

    Page<Comment> findByParentid(String parentid, Pageable pageable);

}
