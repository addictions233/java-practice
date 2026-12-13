package com.one.es.v8.dsl;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.one.es.v8.client.ESClientBuilder;
import com.one.es.v8.entity.Employee;

import java.io.IOException;

/**
 * 使用 es的 dsl 查询语句
 */
public class DslQueryService {

    private static final ElasticsearchClient CLIENT = ESClientBuilder.initESClient();

    private static final String INDEX = "employee";

    public static void main(String[] args) throws IOException {
        searchAll();
    }

    public static void searchAll() throws IOException {
        SearchResponse<Employee> response = CLIENT.search(s -> {
            return s.index(INDEX)
                    .query(q -> q.matchAll(m -> m))  // match_all
                    .size(5)  // 限制size
                    .sort(sort -> sort.field(f -> f.field("age").order(SortOrder.Desc))); // 降序 Desc
        }, Employee.class);

        for (Hit<Employee> hit : response.hits().hits()) {
            System.out.println("文档_id:" + hit.id());
            // source字段保存的文档JSON完整内容
            System.out.println(hit.source());
        }
    }
}
