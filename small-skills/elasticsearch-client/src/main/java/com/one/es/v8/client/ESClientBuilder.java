package com.one.es.v8.client;

import co.elastic.clients.elasticsearch.*;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.InfoResponse;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.ElasticsearchTransport;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import org.apache.http.HttpHost;
import org.apache.http.auth.*;
import org.apache.http.client.*;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.impl.client.*;
import org.apache.http.ssl.*;
import org.elasticsearch.client.*;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.security.KeyStore;
import java.security.cert.*;


/**
 * 新版本使用Elasticsearch Java创建的ES客户端连接对象
 */
public class ESClientBuilder {

    public static void main(String[] args) throws Exception {
        initESClient();
    }

    /**
     * 客户端应作为全局单例复用，不要每次请求都创建；Spring 中可注册为 Bean，并在销毁时调用 transport.close()
     *
     * @return ElasticsearchClient
     */
    public static ElasticsearchClient initESClient() {
        // 创建客户端认证对象
        final CredentialsProvider credentialsProvider = new BasicCredentialsProvider();
        // 基于用户名和密码的身份认证
        credentialsProvider.setCredentials(AuthScope.ANY,
                new UsernamePasswordCredentials("elastic", "elastic"));
        // 使用http协议的客户端和服务端之间的通讯
        RestClient restClient = RestClient.builder(new HttpHost("localhost", 9400, "http"))
                .setHttpClientConfigCallback(httpClientBuilder ->
                        httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider))
                .build();

        // 客户端和 Transport 应作为单例复用，不能每次请求都创建和关闭。
        ElasticsearchTransport transport = new RestClientTransport(
                restClient, new JacksonJsonpMapper());
        // 同步的ES客户端对象
        ElasticsearchClient client = new ElasticsearchClient(transport);

        // 打印客户端信息
        try {
            InfoResponse info = client.info();
            System.out.println(info.clusterName() + "/" + info.version().number());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
//        // 异步的ES客户端对象
//        ElasticsearchAsyncClient asyncClient = new ElasticsearchAsyncClient(transport);
//        // 同步、异步客户端可以共享同一个 Transport，应用关闭时只需关闭一次。
//        transport.close();

        return client;
    }

    /**
     * 同步客户端是 ElasticsearchClient，异步客户端是 ElasticsearchAsyncClient。
     * 二者底层连接配置完全相同，都基于 RestClient 和 ElasticsearchTransport，且都是线程安全的。
     *
     * @return ElasticsearchAsyncClient
     * @throws Exception 异常
     */
    public static ElasticsearchAsyncClient initAsyncESClient() throws Exception {
        // 获取客户端对象
        final CredentialsProvider credentialsProvider = new BasicCredentialsProvider();
        credentialsProvider.setCredentials(AuthScope.ANY,
                new UsernamePasswordCredentials("elastic", "elastic"));

        // 使用Https时加载CA证书
        Path caCertificatePath = Paths.get("ca.crt");
        CertificateFactory factory =
                CertificateFactory.getInstance("X.509");
        Certificate trustedCa;
        try (InputStream is = Files.newInputStream(caCertificatePath)) {
            trustedCa = factory.generateCertificate(is);
        }
        KeyStore trustStore = KeyStore.getInstance("pkcs12");
        trustStore.load(null, null);
        trustStore.setCertificateEntry("ca", trustedCa);
        SSLContextBuilder sslContextBuilder = SSLContexts.custom()
                .loadTrustMaterial(trustStore, null);
        final SSLContext sslContext = sslContextBuilder.build();

        // 使用https协议进行客户端和服务端之间的通讯
        RestClient restClient = RestClient.builder(new HttpHost("localhost", 9200, "https"))
                .setHttpClientConfigCallback(httpClientBuilder ->
                        httpClientBuilder.setSSLContext(sslContext)
                                .setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)
                                .setDefaultCredentialsProvider(credentialsProvider))
                .build();
        ElasticsearchTransport transport = new RestClientTransport(
                restClient, new JacksonJsonpMapper());
//        // 同步的ES客户端对象
//        ElasticsearchClient client = new ElasticsearchClient(transport);
//        transport.close();
        // 构建异步的ES客户端对象
        ElasticsearchAsyncClient asyncClient = new ElasticsearchAsyncClient(transport);

        // 异步客户端执行的结果返回的是 CompletableFuture
        // 查询 API 同样返回 CompletableFuture
        asyncClient.info()
                .thenAccept(info -> {
                    System.out.println(info.version().number());
                })
                .exceptionally(error -> {
                    error.printStackTrace();
                    return null;
                })
                .join(); // join() 等待异步任务执行结束, 仅用于演示

        return asyncClient;
    }
}
