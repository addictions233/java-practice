package com.one.redisson;

import org.redisson.Redisson;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;

import java.io.IOException;

/**
 * 读取 redisson.yml 配置文件来创建 redisson 客户端
 */
public class RedissonConfigTest {
    public static void main(String[] args) throws IOException {
        Config config = Config.fromYAML(RedissonConfigTest.class.getClassLoader().getResource("redisson.yml"));
        RedissonClient redisson = Redisson.create(config);
        RMap<Object, Object> hash = redisson.getMap("hash");
        hash.put("name", "xhz");
        String name = hash.get("name").toString();
        System.out.println(name);//xhz
        redisson.shutdown();
    }
}