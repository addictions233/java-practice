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
import com.one.es.v8.entity.InsuranceProductInfo;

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

    private static final String INDEX = "insurance_product_info";

    public static void main(String[] args) throws IOException {
        InsuranceProductInfo productInfo = new InsuranceProductInfo("1", "理财产品G",
                "24.99%", "超级无敌加倍收益");
        putDocument(productInfo);
        System.out.println(exists("z7qIaqIBP2EoMHqv48u0"));

    }

    public static void putDocument(InsuranceProductInfo productInfo) throws IOException {
        // 创建文档
        IndexRequest<InsuranceProductInfo> indexRequest = new IndexRequest.Builder<InsuranceProductInfo>()
                .index(INDEX)
                // 如果 _id不存在则新增文档
                // 使用默认的 index 模式并指定相同 _id，不会报重复错误，而是全量覆盖
                .id(productInfo.getId())
                .document(productInfo) // 指定文档对象
                .build();
        final IndexResponse index = esClient.index(indexRequest);
        System.out.println("文档操作结果:" + index.result());
    }

    public static void createDocument(InsuranceProductInfo productInfo) throws IOException {
        // 使用 create 模式, 如果文档_id已经存在 会报错
        CreateResponse response = esClient.create(c -> c
                .index(INDEX)
                .id("1001")
                .document(productInfo));
        System.out.println(response.result());
    }

    public static void bulkPutDocument(List<InsuranceProductInfo> productInfos) throws IOException {
        // 批量创建文档
        List<BulkOperation> operations = productInfos.stream().map(
                productInfo -> {
                    CreateOperation<InsuranceProductInfo> createOperation = new CreateOperation.Builder<InsuranceProductInfo>()
                            .index(INDEX)
                            .id(productInfo.getId())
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

    public static boolean exists(String id) throws IOException {
        return esClient.exists(e -> e
                        .index(INDEX)
                        .id(id))
                .value();
    }

    public static void updatePrice(String id, long price) throws IOException {
        UpdateResponse<ProductInfo> response = esClient.update(u -> u
                        .index(INDEX)
                        .id(id)
                        .doc(Collections.singletonMap("price", price))
                        .docAsUpsert(false),
                ProductInfo.class);

        System.out.println(response.result());
    }


    public static List<InsuranceProductInfo> searchByName(String keyword) throws IOException {
        SearchResponse<InsuranceProductInfo> response = esClient.search(s -> s
                        .index(INDEX)
                        .from(0)
                        .size(10)
                        .query(q -> q.match(m -> m
                                .field("name")
                                .query(keyword))),
                InsuranceProductInfo.class);

        List<InsuranceProductInfo> result = new ArrayList<>();
        for (Hit<InsuranceProductInfo> hit : response.hits().hits()) {
            System.out.println("文档ID：" + hit.id() + "，得分：" + hit.score());
            result.add(hit.source());
        }
        return result;
    }


    public static void deleteDocumentById(String id) throws IOException {
        // 删除文档
        DeleteRequest deleteRequest = new DeleteRequest.Builder()
                .index(INDEX)
                .id(id)
                .build();
        DeleteResponse deleteResponse = esClient.delete(deleteRequest);
        System.out.println(deleteResponse.result());
    }

    public static void lambdaPutDocument(InsuranceProductInfo productInfo) throws IOException {
        // 创建文档
        Result result = esClient.index(req -> req
                        .index(INDEX)
                        .id(productInfo.getId())
                        .document(productInfo))
                .result();
        System.out.println(result);
    }

    public static void lambdaBulkPutDocument(List<InsuranceProductInfo> productInfos) throws IOException {
        // 批量创建文档
        esClient.bulk(req -> {
            productInfos.forEach(productInfo -> {
                req.operations(b -> {
                    b.create(d -> d.id(productInfo.getId())
                            .index(INDEX)
                            .document(productInfo));
                    return b;
                });
            });
            return req;
        });
    }

    public static void lambdaDeleteDocument() throws IOException {
        // 删除文档
        DeleteResponse deleteResponse = esClient.delete(req -> req.index(INDEX).id("1001"));
        System.out.println(deleteResponse.result());
    }

    public static void queryDocument() throws IOException {
        final SearchRequest.Builder searchRequestBuilder = new SearchRequest.Builder().index(INDEX);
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
        SearchResponse<InsuranceProductInfo> search = esClient
                .search(req -> {
                    req.index(INDEX)
                            .query(q -> q.match(m -> m.field("city").query("beijing")));
                    return req;
                }, InsuranceProductInfo.class);
        System.out.println(search);

    }
}
