package com.one;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 自己手写一个 mini版本的 Gateway
 */
@SpringBootApplication
public class MyGatewayApplication {

    public static void main(String[] args) {
        // 使用 spring webflux 默认启动的是 Netty 服务
        SpringApplication.run(MyGatewayApplication.class, args);
    }
}
