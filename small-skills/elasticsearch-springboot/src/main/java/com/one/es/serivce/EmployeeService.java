package com.one.es.serivce;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.stereotype.Service;

@Service
public class EmployeeService {

    @Autowired
    ElasticsearchRestTemplate elasticsearchRestTemplate;
}
