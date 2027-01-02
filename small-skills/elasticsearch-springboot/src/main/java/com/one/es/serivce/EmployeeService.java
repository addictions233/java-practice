package com.one.es.serivce;


import com.alibaba.fastjson2.JSON;
import com.one.es.entity.Employee;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.IndexQuery;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.core.query.StringQuery;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {

    /**
     * 使用 spring data es 提供的 elasticsearchTemplate 对象
     * 它继承了 ElasticsearchOperations
     */
    @Autowired
    ElasticsearchTemplate elasticsearchTemplate;

    public void bulkSave(List<Employee> employeeList) {
        List<IndexQuery> indexQueryList = employeeList.stream().map(
                employee -> {
                    IndexQuery indexQuery = new IndexQuery();
                    // 设置ID
                    indexQuery.setId(String.valueOf(employee.getId()));
                    // 设置source
                    indexQuery.setSource(JSON.toJSONString(employee));
                    return indexQuery;
                }
        ).toList();
        // 批量新增文档
        elasticsearchTemplate.bulkIndex(indexQueryList, Employee.class);
    }

    /**
     * 实现条件查询
     * GET /employee/_search
     * {
     * "query": {
     * "term": {
     * "name": {
     * "value": "zhangsan"
     * }
     * }
     * }
     * }
     */
    public void termQuery() {
        // 定义查询语句
        String queryString = """
                "term": {
                    "name": {
                        "value": "zhangsan"
                    }
                }
                """;
        // 1. 构建 stringQuery
        Query query = new StringQuery(queryString);

        // 2. 通过search 进行查询
        SearchHits<Employee> search = elasticsearchTemplate.search(query, Employee.class);
        for (SearchHit<Employee> searchHit : search.getSearchHits()) {
            System.out.println("search:" + searchHit);
            System.out.println("文档ID:" + searchHit.getId());
            System.out.println("source:" + searchHit.getContent());
        }
    }
}


