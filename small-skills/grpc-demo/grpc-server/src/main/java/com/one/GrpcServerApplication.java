package com.one;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * gRPC 默认使用 HTTP/2 作为底层传输协议，
 * 并通常搭配 Protocol Buffers（Protobuf） 作为接口定义与序列化格式（也可以按需替换成 JSON 等其他序列化方式）。
 * 在需要低延迟和高吞吐的场景下，RPC 比基于 HTTP 的 REST API 更适合。
 * 浏览器原生对 gRPC 协议支持有限，前端直连通常需要 gRPC-Web 或网关/代理做协议转换。
 *
 * @author: wanjunjie
 * @date: 2024/11/01
 */
@SpringBootApplication
public class GrpcServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(GrpcServerApplication.class, args);
    }
}
