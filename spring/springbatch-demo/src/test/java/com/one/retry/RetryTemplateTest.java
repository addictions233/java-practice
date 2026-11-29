package com.one.retry;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.retry.RetryCallback;
import org.springframework.retry.RetryContext;
import org.springframework.retry.support.RetryTemplate;

@SpringBootTest
public class RetryTemplateTest {

    @Autowired
    private RetryTemplate retryTemplate;

    @Test
    public void retryTest() throws Throwable {
        retryTemplate.execute(new RetryCallback<Object, Throwable>() {
            @Override
            public Object doWithRetry(RetryContext retryContext) throws Throwable {
                // TODO 执行业务逻辑

                return "success";
            }
        });
    }
}
