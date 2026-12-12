package com.one.es.v8.service;

import co.elastic.clients.elasticsearch.ElasticsearchAsyncClient;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.indices.*;
import com.one.es.v8.client.ESClientBuilder;

import java.io.IOException;

/**
 * 操作ES中的索引index 相当于数据库中一张表
 */
public class IndexOperate {

    /**
     * ES的同步客户端
     */
    public static ElasticsearchClient esClient;

    /**
     * ES的异步客户端
     */
    public static ElasticsearchAsyncClient asyncEsClient;

    static {
        esClient = ESClientBuilder.initESClient();
    }

    public static void main(String[] args) throws IOException {
//        putIndex();
        getIndex();
    }

    public static void putIndex() throws IOException {
        // 判断索引是否已经存在
        // client.indices() 用于索引元数据管理
        boolean exists = esClient.indices()
                .exists(e -> e.index("my_index"))
                .value();
        if (exists) {
            return;
        }
        // 创建索引
        CreateIndexRequest request = new CreateIndexRequest.Builder()
                .index("my_index")
                .aliases("my_index_alias", alias -> alias.isWriteIndex(true)) // 创建别名
                .settings(settings -> settings // 创建 settings: 包含 分片数, 副本数
                        .numberOfShards("1")
                        .numberOfReplicas("0"))
                .mappings(mappings -> mappings  // 创建 mappings: 字段
                        .properties("id", property -> property.integer(value -> value))
                        .properties("name", property -> property.text(value -> value))
                        .properties("desc", property -> property.text(value -> value))
                        .properties("price", property -> property.double_(value -> value))
                        .properties("tags", property -> property.keyword(value -> value))
                        .properties("date", property -> property.date(value -> value.format("yyyy-MM-dd HH:mm:ss||strict_date_optional_time"))))
                .build();
        final CreateIndexResponse createIndexResponse = esClient.indices().create(request);
        System.out.println("创建索引成功：" + createIndexResponse.acknowledged());
    }

    public static void getIndex() throws IOException {
        // 查询索引
        GetIndexRequest getIndexRequest = new GetIndexRequest.Builder()
                .index("my_index").build();
        final GetIndexResponse getIndexResponse = esClient.indices().get(getIndexRequest);
        System.out.println("索引查询成功：" + getIndexResponse.result());
    }

    public static void deleteIndex() throws IOException {
        // 删除索引
        DeleteIndexRequest deleteIndexRequest = new DeleteIndexRequest.Builder()
                .index("my_index").build();
        final DeleteIndexResponse delete = esClient.indices().delete(deleteIndexRequest);
        final boolean acknowledged = delete.acknowledged();
        System.out.println("删除索引成功：" + acknowledged);
    }

    public static void lambdaPutIndex(String indexName) throws IOException {
        // 创建索引
        final boolean acknowledged = esClient.indices()
                .create(p -> p.index(indexName)
                        .settings(s -> s.numberOfReplicas("0").numberOfShards("1")))
                .acknowledged();
        System.out.println("创建索引结果:" + acknowledged);
    }

    public boolean indexExists(String indexName) throws IOException {
        // 判断索引是否已经存在
        return esClient.indices().exists(e -> e.index(indexName)).value();
    }

    public static GetIndexResponse lambdaGetIndex(String indexName) throws IOException {
        // 获取索引
        return esClient.indices().get(g -> g.index(indexName));
    }

    public static boolean lambdaDeleteIndex(String indexName) throws IOException {
        // 删除索引
        return esClient.indices().delete(d -> d.index(indexName)).acknowledged();
    }

    public static void asyncOperate(String indexName) {
        if (asyncEsClient == null) {
            try {
                asyncEsClient = ESClientBuilder.initAsyncESClient();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        // 创建索引: 异步api返回的都是 CompletableFuture
        asyncEsClient.indices().create(req -> {
            req.index(indexName);
            return req;
        }).whenComplete((resp, error) -> {
            System.out.println("回调函数");
            if (resp != null) {
                System.out.println(resp.acknowledged());
            } else {
                error.printStackTrace();
            }
        });

        System.out.println("主线程操作...");
        asyncEsClient.indices().create(req -> {
                    req.index(indexName);
                    return req;
                }).thenApply(CreateIndexResponse::acknowledged)
                .whenComplete((resp, error) -> {
                    System.out.println("回调函数");
                    if (!resp) {
                        System.out.println();
                    } else {
                        error.printStackTrace();
                    }
                });
    }
}
