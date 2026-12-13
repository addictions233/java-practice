package com.one.es.v8.dsl;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch.core.GetResponse;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.json.JsonData;
import com.one.es.v8.client.ESClientBuilder;
import com.one.es.v8.entity.Employee;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * 使用 es的 dsl 查询语句
 */
public class DslQueryService {

    private static final ElasticsearchClient CLIENT = ESClientBuilder.initESClient();

    private static final String INDEX = "employee";

    public static void main(String[] args) throws IOException {
//        searchAll();
//        searchByTerm();
        searchByRange();
    }

    /**
     * 通过文档id查询文档是否存在, 按文档 _id 查询单个文档时，推荐直接使用 get API，而不是 term 查询
     * @param id 文档id
     * @throws IOException IOException
     */
    public static void searchById(String id) throws IOException {
        GetResponse<Employee> response = CLIENT.get(g -> g.index(INDEX).id(id), Employee.class);
        if (!response.found()) {
            System.out.println("文档不存在:" + id);
            return;
        }
        System.out.println("文档_id:" + response.id());
        System.out.println(response.source());
    }

    /**
     * 如果需要通过 search DSL 同时查询一个或多个 _id，使用 ids 查询：
     * @param ids 文档id
     * @throws IOException IOException
     */
    public static void searchByIds(List<String> ids) throws IOException {
        SearchResponse<Employee> response = CLIENT.search(s -> s
                        .index(INDEX)
                        .query(q -> q.ids(i -> i.values(ids)))
                        .size(20),
                Employee.class);

        for (Hit<Employee> hit : response.hits().hits()) {
            System.out.println("文档_id：" + hit.id());
            System.out.println(hit.source());
        }
    }

    /**
     * match_all 匹配所有文档
     * @throws IOException IOException
     */
    public static void searchAll() throws IOException {
        SearchResponse<Employee> response = CLIENT.search(s -> {
            return s.index(INDEX)
                    .query(q -> q.matchAll(m -> m))  // match_all
                    .size(5)  // 限制size
                    .source(src -> src.filter(f -> f.includes("name", "age"))) // 只查询source中的name,age
                    .sort(sort -> sort.field(f -> f.field("age").order(SortOrder.Desc))); // 降序 Desc
        }, Employee.class);

        for (Hit<Employee> hit : response.hits().hits()) {
            System.out.println("文档_id:" + hit.id());
            // source字段保存的文档JSON完整内容
            System.out.println(hit.source());
        }
    }

    /**
     * term 单字段精确匹配查询
     * term检索主要应用于单字段精准匹配的场景。在实战过程中，需要避免将term检索应用于text类型的检索。
     * 进一步说，term检索针对的是非text类型，用于text类型时并不会报错，但检索结果一般会达不到预期。
     * @throws IOException IOException
     */
    public static void searchByTerm() throws IOException {
        SearchResponse<Employee> response = CLIENT.search(s -> s.index(INDEX)
                // 字符串字段通常使用 name.keyword；如果映射中 name 本身就是 keyword 类型，则直接写 "name"
                // 如果字段的类型是text, 会进行分词, 再使用 term精确查询会查不到值
//                .query(q -> q.term(t -> t.field("name.keyword")
//                        .value(FieldValue.of("张三"))))
                // 使用 terms 对多个值进行精确匹配查询
                .query(qu -> qu.terms(te -> te.field("name").terms(v -> v.value(Arrays.asList(
                        FieldValue.of("张三"), FieldValue.of("李四"))))))
                .size(5), Employee.class);
        for (Hit<Employee> hit : response.hits().hits()) {
            System.out.println("文档_id:" + hit.id());
            System.out.println(hit.source());
        }
    }

    /**
     * range 范围查询
     * range检索是Elasticsearch中一种针对指定字段值在给定范围内的文档的检索类型。
     * 这种查询适合对数字、日期或其他可排序数据类型的字段进行范围筛选。
     * range检索支持多种比较操作符，如大于(gt)、大于等于(gte)、小于(lt)和小于等于(lte)等，可以实现灵活的区间查询。
     * @throws IOException IOException
     */
    public static void searchByRange() throws IOException {
        SearchResponse<Employee> response = CLIENT.search(s ->
                        s.index(INDEX)
                                .query(q -> q.range(r -> r.field("age") // 使用 range 进行范围查询
                                        .gt(JsonData.of(18))
                                        .lt(JsonData.of(30))))
                                .size(5)
                , Employee.class);
        for (Hit<Employee> hit : response.hits().hits()) {
            System.out.println("文档_id:" + hit.id());
            System.out.println(hit.source());
        }
    }

    public static void searchByDate() throws IOException {
        SearchResponse<Employee> response = CLIENT.search(s -> s.index(INDEX)
                        .query(q -> q.range(r -> r.field("createTime") // 日期范围查询
                                .gte(JsonData.of("2026-01-01 00:00:00"))
                                .lte(JsonData.of("2026-12-31 23:59:59"))
                                .format("yyyy-MM-dd HH:mm:ss")))
                , Employee.class);
        for (Hit<Employee> hit : response.hits().hits()) {
            System.out.println("文档_id:" + hit.id());
            System.out.println(hit.source());
        }
    }
}
