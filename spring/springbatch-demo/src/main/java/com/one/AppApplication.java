package com.one;

import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @author one
 */
@SpringBootApplication
@EnableScheduling // 用于开启定时任务的配置
@EnableBatchProcessing  // 用于开启批处理作业的配置
@EnableRetry // 开启 Retry 重试
public class AppApplication {
    public static void main(String[] args) {
        SpringApplication.run(AppApplication.class, args);
    }
}