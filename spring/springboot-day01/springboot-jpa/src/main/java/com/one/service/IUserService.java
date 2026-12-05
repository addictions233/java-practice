package com.one.service;


import com.one.model.User;

import java.util.List;

public interface IUserService {

    User queryById(Integer id);

    List<User> query();

    User save(User user);

    Integer update(User user);

    void delete(Integer id);

}
