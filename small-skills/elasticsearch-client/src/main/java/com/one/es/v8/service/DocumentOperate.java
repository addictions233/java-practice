package com.one.es.v8.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.*;
import co.elastic.clients.elasticsearch.core.bulk.BulkOperation;
import co.elastic.clients.elasticsearch.core.bulk.CreateOperation;
import com.one.es.v7.entity.ProductInfo;
import com.one.es.v8.client.ESClientBuilder;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 操作 ES 中的文档 document 相当于操作数据库中的表记录
 */
public class DocumentOperate {

    public static ElasticsearchClient esClient = ESClientBuilder.initESClient();

    public static void main(String[] args) throws IOException {
        ProductInfo productInfo = new ProductInfo(2,"苹果手机", "苹果智能手机，价格实惠便宜",5999, "黑色", LocalDateTime.now());
        putDocument(productInfo);
    }

    public static void putDocument(ProductInfo productInfo) throws IOException {
        // 创建文档
        IndexRequest<ProductInfo> indexRequest = new IndexRequest.Builder<ProductInfo>()
                .index("my_index")
                .id(productInfo.getId().toString())
                .document(productInfo) // 指定文档对象
                .build();
        final IndexResponse index = esClient.index(indexRequest);
        System.out.println("文档操作结果:" + index.result());
    }

    public static void bulkPutDocument(ProductInfo productInfo) throws IOException {
        // 批量创建文档
        final List<BulkOperation> operations = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            CreateOperation<ProductInfo> createOperation = new CreateOperation.Builder<ProductInfo>()
                    .index("my_index")
                    .id("200" + i)
                    .document(productInfo)
                    .build();
            final BulkOperation bulk = new BulkOperation.Builder().create(createOperation).build();
            operations.add(bulk);
        }
        BulkRequest bulkRequest = new BulkRequest.Builder().operations(operations).build();
        // 使用 bulk 进行批量操作, 节省网络开销
        final BulkResponse bulkResponse = esClient.bulk(bulkRequest);
        System.out.println("数据操作成功：" + bulkResponse);
    }

    public static void deleteDocument() throws IOException {
        // 删除文档
        DeleteRequest deleteRequest = new DeleteRequest.Builder()
                .index("my_index")
                .id("1001")
                .build();
        esClient.delete(deleteRequest);
    }

    public static void lambdaOperateDocument(ProductInfo productInfo) throws IOException {
        // 创建文档
        System.out.println(esClient.index(req -> req.index("my_index")
                .id(productInfo.getId().toString())
                .document(productInfo))
                .result());
        // 批量创建文档
        List<ProductInfo> productInfos = new ArrayList<>();
        esClient.bulk(req -> {
            productInfos.forEach(obj -> {
                req.operations(b -> {
                    b.create(d -> d.id(obj.getId().toString())
                            .index("my_index")
                            .document(obj));
                    return b;
                });
            });
            return req;
        });
        // 删除文档
        esClient.delete(req -> req.index("my_index").id("1001"));
    }

    public static void queryDocument() throws IOException {
        final SearchRequest.Builder searchRequestBuilder = new SearchRequest.Builder().index("my_index");
        MatchQuery matchQuery = new MatchQuery.Builder().field("city").query(FieldValue.of("beijing")).build();
        Query query = new Query.Builder().match(matchQuery).build();
        searchRequestBuilder.query(query);
        SearchRequest searchRequest = searchRequestBuilder.build();
        final SearchResponse<Object> search = esClient.search(searchRequest, Object.class);
        System.out.println(search);
    }

    public static void lambdaQueryDocument() throws IOException {
        esClient.search(req -> {
            req.query(q -> q.match(m -> m.field("city").query("beijing")));
            return req;
        }, Object.class);

    }
}
