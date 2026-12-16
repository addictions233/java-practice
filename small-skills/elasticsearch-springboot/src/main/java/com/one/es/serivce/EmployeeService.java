package com.one.es.serivce;


import com.alibaba.fastjson2.JSON;
import com.one.es.entity.Employee;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.query.IndexQuery;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeeService {

    /**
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
}


