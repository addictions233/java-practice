package com.one.jedis.factory;

import redis.clients.jedis.Jedis;

import java.util.concurrent.TimeUnit;

public class JedisPoolFactoryTest {

    public static void main(String[] args) throws InterruptedException {
        //1、建立连接
        Jedis jedis = JedisPoolFactory.getJedis();
        //2、操作redis
        System.out.println("清空数据："+jedis.flushDB());
        System.out.println("判断某个键是否存在："+jedis.exists("xhz"));
        System.out.println("新增<xhz,ctr>键："+jedis.set("xhz","ctr"));
        System.out.println("xhz键是否存在："+jedis.exists("xhz"));
        System.out.println("所有键："+jedis.keys("*"));
        System.out.println("给xhz键设置生存时间："+jedis.expire("xhz",100));
        //sleep1秒
        TimeUnit.SECONDS.sleep(1);
        System.out.println("查看xhz键剩余生存时间："+jedis.ttl("xhz"));
        System.out.println("查看xhz键的编码方式："+jedis.objectEncoding("xhz"));
        System.out.println("查看xhz键的类型："+jedis.type("xhz"));
        System.out.println("获取xhz键："+jedis.get("xhz"));
        System.out.println("删除xhz键："+jedis.del("xhz"));
        //关闭连接
        JedisPoolFactory.close(jedis);
    }
}
