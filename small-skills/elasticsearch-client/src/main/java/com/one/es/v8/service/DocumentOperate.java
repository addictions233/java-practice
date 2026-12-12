package com.one.es.v8.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.Result;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.*;
import co.elastic.clients.elasticsearch.core.bulk.BulkOperation;
import co.elastic.clients.elasticsearch.core.bulk.CreateOperation;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.one.es.v7.entity.ProductInfo;
import com.one.es.v8.client.ESClientBuilder;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 操作 ES 中的文档 document 相当于操作数据库中的表记录
 */
public class DocumentOperate {

    public static ElasticsearchClient esClient = ESClientBuilder.initESClient();

    public static void main(String[] args) throws IOException {
        ProductInfo productInfo = new ProductInfo(2, "苹果手机", "苹果智能手机，价格实惠便宜", 5999, "黑色", LocalDateTime.now());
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

    public static void bulkPutDocument(List<ProductInfo> productInfos) throws IOException {
        // 批量创建文档
        List<BulkOperation> operations = productInfos.stream().map(
                productInfo -> {
                    CreateOperation<ProductInfo> createOperation = new CreateOperation.Builder<ProductInfo>()
                            .index("my_index")
                            .id(productInfo.getId().toString())
                            .document(productInfo)
                            .build();
                    return new BulkOperation.Builder().create(createOperation).build();
                }
        ).collect(Collectors.toList());
        // 构建 BulkRequest
        BulkRequest bulkRequest = new BulkRequest.Builder().operations(operations).build();
        // 使用 bulk 进行批量操作, 节省网络开销
        final BulkResponse bulkResponse = esClient.bulk(bulkRequest);
        if (bulkResponse.errors()) {
            bulkResponse.items().forEach(item -> {
                if (item.error() != null) {
                    System.err.println(item.id() + "：" + item.error().reason());
                }
            });
        }
        System.out.println("数据操作成功：" + bulkResponse);
    }

    public boolean exists(String id) throws IOException {
        return esClient.exists(e -> e
                        .index("my_index")
                        .id(id))
                .value();
    }

    public void updatePrice(String id, long price) throws IOException {
        UpdateResponse<ProductInfo> response = esClient.update(u -> u
                        .index("my_index")
                        .id(id)
                        .doc(Collections.singletonMap("price", price))
                        .docAsUpsert(false),
                ProductInfo.class);

        System.out.println(response.result());
    }


    public List<ProductInfo> searchByName(String keyword) throws IOException {
        SearchResponse<ProductInfo> response = esClient.search(s -> s
                        .index("my_index")
                        .from(0)
                        .size(10)
                        .query(q -> q.match(m -> m
                                .field("name")
                                .query(keyword))),
                ProductInfo.class);

        List<ProductInfo> result = new ArrayList<>();
        for (Hit<ProductInfo> hit : response.hits().hits()) {
            System.out.println("文档ID：" + hit.id() + "，得分：" + hit.score());
            result.add(hit.source());
        }
        return result;
    }


    public static void deleteDocumentById(String id) throws IOException {
        // 删除文档
        DeleteRequest deleteRequest = new DeleteRequest.Builder()
                .index("my_index")
                .id(id)
                .build();
        DeleteResponse deleteResponse = esClient.delete(deleteRequest);
        System.out.println(deleteResponse.result());
    }

    public static void lambdaPutDocument(ProductInfo productInfo) throws IOException {
        // 创建文档
        Result result = esClient.index(req -> req
                        .index("my_index")
                        .id(productInfo.getId().toString())
                        .document(productInfo))
                .result();
        System.out.println(result);
    }

    public static void lambdaBulkPutDocument(List<ProductInfo> productInfos) throws IOException {
        // 批量创建文档
        esClient.bulk(req -> {
            productInfos.forEach(productInfo -> {
                req.operations(b -> {
                    b.create(d -> d.id(productInfo.getId().toString())
                            .index("my_index")
                            .document(productInfo));
                    return b;
                });
            });
            return req;
        });
    }

    public static void lambdaDeleteDocument() throws IOException {
        // 删除文档
        DeleteResponse deleteResponse = esClient.delete(req -> req.index("my_index").id("1001"));
        System.out.println(deleteResponse.result());
    }

    public static void queryDocument() throws IOException {
        final SearchRequest.Builder searchRequestBuilder = new SearchRequest.Builder().index("my_index");
        MatchQuery matchQuery = new MatchQuery.Builder()
                .field("city")
                .query(FieldValue.of("beijing"))
                .build();
        Query query = new Query.Builder().match(matchQuery).build();
        searchRequestBuilder.query(query);
        SearchRequest searchRequest = searchRequestBuilder.build();
        final SearchResponse<Object> search = esClient.search(searchRequest, Object.class);
        System.out.println(search);
    }

    public static void lambdaQueryDocument() throws IOException {
        SearchResponse<ProductInfo> search = esClient.search(req -> {
            req.query(q -> q.match(m -> m.field("city")
                    .query("beijing")));
            return req;
        }, ProductInfo.class);
        System.out.println(search);

    }
}
