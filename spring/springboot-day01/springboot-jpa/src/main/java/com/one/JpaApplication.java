package com.one;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * jpa的全称是 javax persistence api (java的持久层规范)
 * 而 hibernate 是对 jpa 规范的一种实现
 * spring data jpa 底层依赖 hibernate core 核心包来实现其功能
 */
@SpringBootApplication
public class JpaApplication {

    public static void main(String[] args) {
        SpringApplication.run(JpaApplication.class, args);
    }

}
