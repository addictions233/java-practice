package com.one.sharding;

import org.apache.shardingsphere.proxy.Bootstrap;

/**
 * 包装 sharding proxy 的启动类, 在idea中手动启动sharding proxy服务
 * @author one
 */
public final class ShardingProxyApp {

    private ShardingProxyApp() {
    }

    public static void main(String[] args) throws Exception {
        String port = args.length > 0 ? args[0] : "3307";
        String configPath = args.length > 1 ? args[1] : "/conf";
        String addresses = args.length > 2 ? args[2] : "127.0.0.1";
        // ShardingSphere-Proxy Standalone mode started successfully
        // Instance id: ebe6c4d9-de87-49a5-a32d-af5f24a51f4d, IP: 192.168.101.10, port: 3307
        Bootstrap.main(new String[]{port, configPath, addresses});
    }
}
