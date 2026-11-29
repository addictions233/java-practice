package com.one.webflux;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;

/**
 * 启动类: 和普通的SpringBoot工程一样
 */
@SpringBootApplication
@EnableR2dbcRepositories // 支持响应式的非阻塞数据库操作
public class WebFluxApplication {

    public static void main(String[] args) {
        SpringApplication.run(WebFluxApplication.class);
    }
}
