package com.one.spring.service;


import com.one.spring.entity.Comment;

import java.util.List;

public interface CommentService {
    List<Comment> findAll();
    Comment getComment(String id);
    void update(Comment comment);
    void insert(Comment comment);
    void insertAll(List<Comment> comment);
    void remove(String id);
}
