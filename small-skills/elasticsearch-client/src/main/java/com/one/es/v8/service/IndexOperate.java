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

    public static void operateIndex() throws IOException {
        // 创建索引
        CreateIndexRequest request = new CreateIndexRequest.Builder()
                .index("myindex")
                .aliases("myindex_alias", alias -> alias.isWriteIndex(true))
                .settings(settings -> settings
                        .numberOfShards("1")
                        .numberOfReplicas("0"))
                .mappings(mappings -> mappings
                        .properties("id", property -> property.integer(value -> value))
                        .properties("name", property -> property.text(value -> value))
                        .properties("desc", property -> property.text(value -> value))
                        .properties("price", property -> property.double_(value -> value))
                        .properties("tags", property -> property.keyword(value -> value))
                        .properties("date", property -> property.date(value ->
                                value.format("yyyy-MM-dd HH:mm:ss||strict_date_optional_time"))))
                .build();
        final CreateIndexResponse createIndexResponse = esClient.indices().create(request);
        System.out.println("创建索引成功：" + createIndexResponse.acknowledged());

        // 查询索引
        GetIndexRequest getIndexRequest = new GetIndexRequest.Builder()
                .index("myindex").build();
        final GetIndexResponse getIndexResponse = esClient.indices().get(getIndexRequest);
        System.out.println("索引查询成功：" + getIndexResponse.result());

        // 删除索引
        DeleteIndexRequest deleteIndexRequest = new DeleteIndexRequest.Builder()
                .index("myindex").build();
        final DeleteIndexResponse delete = esClient.indices().delete(deleteIndexRequest);
        final boolean acknowledged = delete.acknowledged();
        System.out.println("删除索引成功：" + acknowledged);
    }

    public static void lambdaOperateIndex() throws IOException {
        // 创建索引
        final Boolean acknowledged = esClient.indices()
                .create(p -> p.index(""))
                .acknowledged();
        System.out.println("创建索引结果:" + acknowledged);

        // 获取索引
        System.out.println(esClient.indices().get(req -> req.index("myindex1")).result());

        // 删除索引
        esClient.indices().delete(reqbuilder -> reqbuilder.index("myindex")).acknowledged();
    }



    public static void asyncOperate() {
        if (asyncEsClient == null) {
            try {
                asyncEsClient = ESClientBuilder.initAsyncESClient();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        // 创建索引
        asyncEsClient.indices().create(req -> {
            req.index("newindex");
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
            req.index("newindex");
            return req;
        }).thenApply(resp -> {
            return resp.acknowledged();
        }).whenComplete((resp, error) -> {
            System.out.println("回调函数");
            if (!resp) {
                System.out.println();
            } else {
                error.printStackTrace();
            }
        });
    }
}
