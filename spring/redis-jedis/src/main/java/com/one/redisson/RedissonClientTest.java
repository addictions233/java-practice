package com.one.redisson;

import org.redisson.Redisson;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;

import java.io.IOException;

/**
 * Redisson是架设再redis基础上的一个Java驻内存数据网格（In-Memory Data Grid）。
 * 它不仅将原生的redis Hash、List、Set、String等数据结构封装为Java里大家熟悉的Map、List、Set、Object Bucket等数结构，
 * 并在此基础上还提供了许多分布式服务，比如分布式锁、分布式对象、分布式集合、分布式调度任务等。
 */
public class RedissonClientTest {
    public static void main(String[] args) throws IOException {
        Config config = new Config();
        config.useSingleServer()
                .setAddress("redis://127.0.0.1:6379")
//                .setPassword("123456")
                .setDatabase(0);
        //获取客户端
        RedissonClient redisson = Redisson.create(config);
        //哈希结构
        RMap<Object, Object> hash = redisson.getMap("hash");
        hash.put("name","xhz");
        String name = hash.get("name").toString();
        System.out.println(name);//xhz
        //关闭客户端
        redisson.shutdown();
    }
}