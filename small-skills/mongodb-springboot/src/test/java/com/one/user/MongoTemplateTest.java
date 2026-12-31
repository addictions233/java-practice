package com.one.user;

import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import com.one.mongo.client.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;
import java.util.regex.Pattern;

@RunWith(SpringRunner.class)
@SpringBootTest
public class MongoTemplateTest {

    @Autowired
    public MongoTemplate mongoTemplate;


    @Test
    public void testAdd() {
        User user = new User();
        user.setUsername("天龙人");
        user.setAge(19);
        user.setEmail("asdasdasd@gamil.com");
        user.setCreateDate("2017-12-02");
        User row = mongoTemplate.insert(user);
        System.out.println(row);

//        System.out.println(user);
    }


    @Test
    public void testFind() {
        // 全查
        List<User> all =
                mongoTemplate.findAll(User.class);
        all.forEach(System.out::println);
        // 根据条件找找
        Query query = new Query(Criteria.where("name").is("天龙人").and("age").lt(20));
        List<User> users = mongoTemplate.find(query, User.class);
        users.forEach(System.out::println);

        // 根据id找
        User user = mongoTemplate.findById("65a4d3a9116a6a34fd15f93e", User.class);
        System.out.println(user);

        // 分页查找

        int pageNo = 1;
        int pageSize = 10;

        int totalCount = (int) mongoTemplate.count(query, User.class);
        List<User> userList = mongoTemplate.find(query.skip((pageNo - 1) * pageSize).limit(pageSize), User.class);

        userList.forEach(System.out::println);
    }

    // 修改
    @Test
    public void testUpdate() {
        User user = mongoTemplate.findById("65a4d3a9116a6a34fd15f93e", User.class);

        Update update = new Update();
        update.set("name", "大傻逼");
        Query query = new Query(Criteria.where("id").is(user.getId()));

        UpdateResult upsert = mongoTemplate.upsert(query, update, User.class);
        long matchedCount = upsert.getMatchedCount();
        System.out.println(matchedCount);
    }
    // 删除

    @Test
    public void delete() {
        Query query = new Query(Criteria.where("name").is("zhangsan"));
        DeleteResult row = mongoTemplate.remove(query);
        System.out.println(row.getDeletedCount());
    }

    // 模糊匹配
    @Test
    public void test() {
        String name = "龙人";

        String regex = String.format("%s%s%s", "^.*", name, ".*$");
        Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        Query query = new Query(Criteria.where("name").regex(pattern));
        List<User> userList = mongoTemplate.find(query, User.class);
        System.out.println(userList);
    }

}
