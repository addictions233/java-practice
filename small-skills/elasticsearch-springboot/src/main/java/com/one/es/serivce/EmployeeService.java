package com.one.es.serivce;


import co.elastic.clients.elasticsearch.ElasticsearchClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.stereotype.Service;

@Service
public class EmployeeService {

    /**
     * 它继承了 ElasticsearchOperations
     */
    @Autowired
    ElasticsearchTemplate elasticsearchTemplate;
}
