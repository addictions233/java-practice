package com.one.es.v8.dsl;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch.core.GetResponse;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.json.JsonData;
import com.one.es.v8.client.ESClientBuilder;
import com.one.es.v8.entity.Employee;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 使用 es的 dsl 查询语句
 */
public class DslQueryService {

    private static final ElasticsearchClient CLIENT = ESClientBuilder.initESClient();

    private static final String INDEX = "employee";

    public static void main(String[] args) throws Exception {
//        searchAll();
//        searchByTerm();
//        searchByRange();
//        searchByMatch("广州白云山公园");

        searchByBool("张三");
    }

    /**
     * 通过文档id查询文档是否存在, 按文档 _id 查询单个文档时，推荐直接使用 get API，而不是 term 查询
     *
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
     *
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
     *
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
     *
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
     *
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

    /**
     * match——分词查询
     * match查询是一种全文搜索查询，它使用分析器将查询字符串分解成单独的词条，并在倒排索引中搜索这些词条。
     * match查询适用于文本字段，并且可以通过多种参数来调整搜索行为。
     *
     * @throws Exception Exception
     */
    public static void searchByMatch(String keyword) throws Exception {
        SearchResponse<Employee> response = CLIENT.search(s -> s.index(INDEX)
                        // 使用match进行分词查询, 适合 text 字段，默认分词之间是 OR 关系
                        .query(q -> q.match(m -> m.field("address")
                                .query(FieldValue.of(keyword))
                                // 如果要求所有分词都必须匹配，可以追加 .operator(Operator.And)
                                .operator(Operator.Or)))
                        .size(10)
                , Employee.class);
        for (Hit<Employee> hit : response.hits().hits()) {
            System.out.println("文档_id:" + hit.id());
            // 得分越高越靠前
            System.out.println("得分:" + hit.score());
            System.out.println(hit.source());
        }
    }

    /**
     * multi_match 表示同一个查询词在多个字段中进行 match 查询
     *
     * @param keyword 关键词
     * @throws IOException IOException
     */
    public static void searchByMultiMatch(String keyword) throws IOException {
        SearchResponse<Employee> response = CLIENT.search(s -> s
                        .index(INDEX)
                        // 使用 multiMatch进行 一个词在多个字段中进行匹配
                        .query(q -> q.multiMatch(m -> m
                                .query(keyword)
                                // "name^3" 表示提高 name 字段的权重，权重为其他字段的 3 倍
                                .fields("name^3", "address", "remark")
                                // Operator.And 要求查询词分词后的所有词都匹配；默认是 Or。
                                .operator(Operator.And)))
                        .size(10),
                Employee.class);

        for (Hit<Employee> hit : response.hits().hits()) {
            System.out.println("文档_id：" + hit.id());
            System.out.println("得分：" + hit.score());
            System.out.println(hit.source());
        }
    }

    /**
     * bool query布尔查询
     * 布尔查询可以按照布尔逻辑条件组织多条查询语句，只有符合整个布尔条件的文档才会被搜索出来
     * @param keyword 关键词
     * @throws IOException IOException
     */
    public static void searchByBool(String keyword) throws IOException {
        SearchResponse<Employee> response = CLIENT.search(s -> s.index(INDEX)
                        .query(q -> q.bool(b -> b
                                        //  must：必须匹配，参与相关性评分
                                        .must(m -> m.multiMatch(mm -> mm.query(keyword)
                                                .fields("name", "address", "remark")))
                                        // filter：必须匹配，但不计算评分，通常用于精确值、范围查询
                                        .filter(f -> f.term(t -> t.field("sex").value(FieldValue.of(1))))
                                        // mustNot：必须不匹配
                                        .mustNot(n -> n.match(m -> m.field("remark").query("已作废")))
                                        // should：可选条件，命中后可以提高评分
                                        .should(s1 -> s1.match(m -> m.field("name").query(keyword)))
                                        .should(s2 -> s2.match(m -> m.field("address").query(keyword)))
                                        // minimumShouldMatch("1")：至少命中一个 should 条件。
                                        // 由于示例中已经存在 must/filter，不设置时 should 默认不是强制条件；
                                        // 如果只想让 should 提升评分，可以删除该配置
                                        .minimumShouldMatch("1")
                                )
                        )
                , Employee.class);
        for (Hit<Employee> hit : response.hits().hits()) {
            System.out.println("文档_id：" + hit.id());
            System.out.println("得分：" + hit.score());
            System.out.println(hit.source());
        }
    }

    /**
     * highlight 关键字: 可以让符合条件的文档中的关键词高亮。
     * @param keyword 关键字
     * @throws IOException IOException
     */
    public static void searchWithHighlight(String keyword) throws IOException {
        SearchResponse<Employee> response = CLIENT.search(s -> s
                        .index(INDEX)
                        .query(q -> q.multiMatch(m -> m
                                .query(keyword)
                                .fields("name", "address", "remark")))
                        .highlight(h -> h
                                .preTags("<em>")
                                .postTags("</em>")
                                .fields("name", f -> f)
                                .fields("address", f -> f)
                                .fields("remark", f -> f
                                        // fragmentSize(80) 表示每个片段的长度，
                                        .fragmentSize(80)
                                        // numberOfFragments(2) 表示最多返回两个片段。
                                        .numberOfFragments(2)))
                        .size(10),
                Employee.class);

        for (Hit<Employee> hit : response.hits().hits()) {
            System.out.println("文档_id：" + hit.id());
            System.out.println("原始文档：" + hit.source());
            // 高亮结果位于 hit.highlight() 中，不会自动替换 hit.source() 里的原始内容。

            Map<String, List<String>> highlight = hit.highlight();
            if (highlight != null) {
                highlight.forEach((field, fragments) ->
                        System.out.println(field + " 高亮片段：" + fragments));
            }
        }
    }
}
