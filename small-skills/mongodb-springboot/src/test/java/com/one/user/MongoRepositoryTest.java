package com.one.user;

import com.one.mongo.client.entity.User;
import com.one.mongo.spring.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.*;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;

@SpringBootTest
@RunWith(SpringRunner.class)
public class MongoRepositoryTest {

    @Autowired
    public UserRepository repository;


    // 添加
    @Test
    public void testAdd() {
        User user = User.builder().username("张三").age(145).email("123712309@qq.com").build();
        repository.insert(user);
    }

    // 查找
    @Test
    public void testFind() {
        ExampleMatcher exampleMatcher = ExampleMatcher.matching()
                .withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING)
                .withIgnoreCase(true);
        User user = new User();
        user.setUsername("三");
        Example<User> userExample = Example.of(user, exampleMatcher);
        List<User> userList = repository.findAll(userExample);
        userList.forEach(System.out::println);
    }


    // 删除
    @Test
    public void testDelete() {
        User user = new User();
        user.setUsername("张三");
        repository.delete(user);
    }


    @Test
    public void findUsersPage() {
        Sort sort = Sort.by(Sort.Direction.DESC, "age");
        ///0为第一页
        Pageable pageable = PageRequest.of(0, 10, sort);
        //创建匹配器，即如何使用查询条件
        ExampleMatcher matcher = ExampleMatcher.matching() //构建对象
                .withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING) //改变默认字符串匹配方式：模糊查询
                .withIgnoreCase(true); //改变默认大小写忽略方式：忽略大小写
        User user = new User();
        user.setUsername("三");
        //创建实例
        Example<User> example = Example.of(user, matcher);
        Page<User> pages = repository.findAll(example, pageable);
        System.out.println(pages);
    }

}