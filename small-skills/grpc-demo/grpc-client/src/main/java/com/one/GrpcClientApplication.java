package com.one;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * gRPC（gRPC Remote Procedure Call）是一种高性能、开源的远程过程调用（RPC）框架，由 Google 开发。
 * 它基于 HTTP/2 协议，使用 Protocol Buffers（简称 Protobuf）作为接口描述语言和数据序列化格式，
 * 旨在提供高效、低延迟的跨语言、跨平台通信。gRPC 广泛用于微服务架构、分布式系统以及需要高性能通信的场景，如云服务、区块链、跨链桥等。
 *
 * @author: wanjunjie
 * @date: 2024/11/01
 */
@SpringBootApplication
public class GrpcClientApplication {

    public static void main(String[] args) {
        SpringApplication.run(GrpcClientApplication.class, args);
    }
}
