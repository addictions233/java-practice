package com.one.longpolling;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.async.DeferredResult;

import java.util.concurrent.CompletableFuture;

/**
 * 在 Spring Boot 中实现长轮询，最常用且优雅的方式是基于 Spring MVC 的 DeferredResult
 * （异步释放 Servlet 工作线程，有消息或超时再写回响应）
 *
 * @author one
 */
@Slf4j
@RestController
@RequestMapping("polling")
public class LongPollingController {

    private static final long TIME_OUT = 3000L;

    @GetMapping(path = "watch")
    @ResponseBody
    public DeferredResult<String> watch(@RequestParam String sleepTime) {
        // 设置超时时间和超时返回值
        DeferredResult<String> deferredResult = new DeferredResult<>(TIME_OUT, "get result time out");

        // 模拟后台线程塞入值
        new Thread(() -> {
            try {
//                Thread.sleep(1000);
                Thread.sleep(4000); // 超时返回 get result time out
                // 使用 DeferredResult 包装本来需要返回的值
                deferredResult.setResult("get result success");
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }).start();

        return deferredResult;
    }

    /**
     * 阻塞式的 REST 接口: 请求处理线程被阻塞，直到处理完完整的请求并返回结果为止
     *
     * @return ResponseEntity
     */
    @GetMapping("/process-blocking")
    public ResponseEntity<?> handleReqSync() {
        // ...
        return ResponseEntity.ok("ok");
    }

    /**
     * 使用 DeferredResult的非阻塞REST
     *
     * @return DeferredResult
     */
    @GetMapping("/async-deferredResult")
    public DeferredResult<ResponseEntity<?>> handleReqDefResult() {
        log.info("Received async-deferredResult request");
        DeferredResult<ResponseEntity<?>> deferredResult = new DeferredResult<>();

        // 使用DeferredResult注册三种回调类型：完成，超时和错误回调
        deferredResult.onCompletion(() -> {
            log.info("process success");
        });

        deferredResult.onError(e -> {
            log.error("process error:" + e);
            deferredResult.setErrorResult(
                    ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body("an error occurred"));
        });

        deferredResult.onTimeout(() -> {
            deferredResult.setErrorResult(
                    ResponseEntity.status(HttpStatus.REQUEST_TIMEOUT)
                            .body("request timeout")
            );
        });

        CompletableFuture.runAsync(() -> {
            log.info("Processing in separate thread");
            try {
                Thread.sleep(6000);
            } catch (InterruptedException e) {
                log.error("execute error:", e);
            }
            deferredResult.setResult(ResponseEntity.ok("ok"));
        });

        log.info("servlet thread freed");
        return deferredResult;
    }

}
