package com.one.spring.service.impl;

import com.one.spring.dao.CommentDao;
import com.one.spring.entity.Comment;
import com.one.spring.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {
    @Autowired
    private CommentDao commentDao;
    @Override
    public List<Comment> findAll() {
        return commentDao.findAll();
    }

    @Override
    public Comment getComment(String id) {
        return commentDao.getComment(id);
    }

    @Override
    public void update(Comment comment) {
        commentDao.update(comment);
    }

    @Override
    public void insert(Comment comment) {
        commentDao.insert(comment);
    }

    @Override
    public void insertAll(List<Comment> comment) {
        commentDao.insertAll(comment);
    }

    @Override
    public void remove(String id) {
        commentDao.remove(id);
    }
}