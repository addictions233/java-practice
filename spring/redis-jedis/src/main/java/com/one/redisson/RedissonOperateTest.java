package com.one.redisson;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.redisson.Redisson;
import org.redisson.api.RBucket;
import org.redisson.api.RList;
import org.redisson.api.RMap;
import org.redisson.api.RSet;
import org.redisson.api.RSortedSet;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class RedissonOperateTest {

    public static void main(String[] args) throws IOException {
        Config config = Config.fromYAML(RedissonOperateTest.class.getClassLoader().getResource("redisson.yml"));
        RedissonClient redisson = Redisson.create(config);

        //1、字符串操作
        RBucket<Object> name = redisson.getBucket("string");
        //设置value和key的过期时间
        name.set("xhz",10, TimeUnit.SECONDS);
        //获取key为name的value
        System.out.println(redisson.getBucket("string").get().toString());

        //2、对象操作（切记要实现Serializable接口
        User user=new User("xhz",18);
        RBucket<Object> obj = redisson.getBucket("obj");
        obj.set(user,10,TimeUnit.SECONDS);
        System.out.println(redisson.getBucket("obj").get());

        //3、哈希操作
        RMap<Object, Object> map = redisson.getMap("map");
        //设置key为map的value值
        map.put("name","张三");
        map.put("age","18");
        //设置过期时间
        map.expire(10,TimeUnit.SECONDS);
        //打印value
        for (Map.Entry<Object, Object> entry : redisson.getMap("map").entrySet()) {
            System.out.println("key = "+entry.getKey()+": value = "+entry.getValue());
        }

        //4、list操作(支持对象操作列表）
        RList<Object> list = redisson.getList("list");
        User user1=new User("张三",18);
        User user2=new User("李四",20);
        list.expire(10,TimeUnit.SECONDS);
        list.add(user1);
        list.add(user2);
        System.out.println(redisson.getList("list"));

        //5、set操作（同样支持对象操作）
        RSet<Object> set = redisson.getSet("set");
        User user3=new User("王五",18);
        User user4=new User("赵六",20);
        set.add(user3);
        set.add(user4);
        set.expire(10,TimeUnit.SECONDS);
        System.out.println(redisson.getSet("set"));

        //6、zset操作（对象操作需要实现Comparable接口并重写比较逻辑）
        RSortedSet<Object> zset = redisson.getSortedSet("zset");
        User user5=new User("王五",18);
        User user6=new User("赵六",19);
        zset.add(user5);
        zset.add(user6);
        System.out.println(redisson.getSortedSet("zset"));
        //7、关闭客户端
        redisson.shutdown();
    }

    @Data
    @AllArgsConstructor
    public static class User {
        private String name;

        private Integer age;
    }
}