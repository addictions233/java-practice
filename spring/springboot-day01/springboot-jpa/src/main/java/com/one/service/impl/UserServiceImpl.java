package com.one.service.impl;


import com.one.dao.IUserDao;
import com.one.model.User;
import com.one.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements IUserService {

    @Autowired
    private IUserDao userDao;

    @Override
    public User queryById(Integer id) {
        Optional<User> user = userDao.findById(id);
        return user.get();
    }

    @Override
    public List<User> query() {
        PageRequest pageRequest = PageRequest.of(1, 3);
        userDao.findAll(null,pageRequest);
        return userDao.findAll();
    }

    @Override
    public User save(User user) {
        return userDao.save(user);
    }

    @Override
    public Integer update(User user) {
        return userDao.save(user).getId();
    }

    @Override
    public void delete(Integer id) {
        userDao.deleteById(id);
    }
}
