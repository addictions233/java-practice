package com.one.es.v8.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.mapping.TypeMapping;
import co.elastic.clients.elasticsearch.indices.CreateIndexResponse;
import co.elastic.clients.elasticsearch.indices.GetMappingResponse;
import co.elastic.clients.elasticsearch.indices.PutMappingResponse;
import com.one.es.v8.client.ESClientBuilder;

import java.io.IOException;

/**
 * 操作 映射mapping
 */
public class MappingOperate {

    public static ElasticsearchClient client = ESClientBuilder.initESClient();

    private static final String INDEX = "my_index";

    public static void createIndexWithMapping() throws IOException {
        boolean exists = client.indices()
                .exists(e -> e.index(INDEX))
                .value();
        if (exists) {
            return;
        }
        CreateIndexResponse createIndexResponse = client.indices().create(c -> c
                .index(INDEX)
                .mappings(m -> m
                        .properties("id", p -> p.integer(i -> i))
                        .properties("name", p -> p.text(t -> t
                                .fields("keyword", f -> f.keyword(k -> k.ignoreAbove(256)))))
                        .properties("description", p -> p.text(t -> t))
                        .properties("price", p -> p.double_(d -> d))
                        .properties("tags", p -> p.keyword(k -> k))
                        .properties("createTime", p -> p.date(d -> d
                                .format("yyyy-MM-dd HH:mm:ss||strict_date_optional_time")))));

        System.out.println("Index创建结果:" + createIndexResponse.acknowledged());
    }

    /**
     * 索引创建后通常只能新增字段，不能直接修改已有字段类型；需要调整字段类型时，一般要创建新索引、重新写入或通过 _reindex 迁移
     * @throws IOException IOException
     */
    public static void addNewField() throws IOException {
        PutMappingResponse putMappingResponse = client.indices().putMapping(p -> p.index(INDEX)
                .properties("remark", f -> f.text(t -> t))
                .properties("status", f -> f.keyword((k -> k))));
        System.out.println("添加field结果:" + putMappingResponse.acknowledged());
    }

    public static TypeMapping getMapping() throws IOException {
        // 查询 mapping
        GetMappingResponse getMappingResponse = client.indices()
                .getMapping(g -> g.index(INDEX));
        return getMappingResponse.result().get(INDEX).mappings();
    }
}
