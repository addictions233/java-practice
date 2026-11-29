package com.one.retry;

import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class RetryBaseUse {

    /**
     * 此方法将执行3次, 且执行间隔为1秒钟
     */
    @Retryable
    public void baseUser() {
        System.out.println("Retry继承使用, 发生时间点:" + (new Date()));
        throw new RuntimeException("执行时报错了..");
    }
}
