package com.one.retry;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class RetryBaseUseTest {

    @Autowired
    private RetryBaseUse retryBaseUse;

    @Test
    public void testRetry() {
        retryBaseUse.baseUser();
    }
}
