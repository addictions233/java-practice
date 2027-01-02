package com.one.es.repository;

import com.one.es.dto.EmployeeQueryParameter;
import com.one.es.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

/**
 * ElasticsearchRepository 是Spring Data Elasticsearch项目中的一个接口，
 * 用于简化对Elasticsearch集群的CRUD操作以及其他高级搜索功能的集成。
 * 这个接口允许开发者通过声明式编程模型来执行数据持久化操作，从而避免直接编写复杂的REST API调用代码。
 */
@Repository
public interface EmployeeRepository extends ElasticsearchRepository<Employee, Long> {

    // 根据方法名称默认是 bool query
    // 等同于 { "query" : { "bool" : { "must" : [ { "query_string" : { "query" : "?", "fields" : [ "name" ] } } ] } }}
    List<Employee> findByName(String name);

    //等同于：
    // {
    //  "query": {
    //    "ids": {
    //      "values": ["id1", "id2", "id3"]
    //    }
    //  }
    //}
    @Query("{\"ids\": {\"values\": ?0 }}")  // 自己手写DSL查询语句
    List<Employee> getByIds(Collection<Long> ids);

    //等同于
    // {
    //  "query": {
    //    "match": {
    //      "address": {
    //        "query": "广州"
    //      }
    //    }
    //  }
    //}
    @Query("{\"match\": {\"address\": {\"query\": \"?0\"}}}")
    Page<Employee> findByAddress(String address1, Pageable pageable);


    // 手动指定 query 查询语法
    @Query("""
            {
              "bool":{
                "must":[
                  {
                    "term":{
                      "name": "#{#name}"
                    }
                  }
                ]
              }
            }
            """)
    Page<Employee> findByName(String name, Pageable pageable);


    // 使用 # 对参数进行取值
    @Query("""
            {
              "bool":{
                "must":[
                  {
                    "term":{
                      "name": "#{#parameter.keyword}"
                    }
                  }
                ]
              }
            }
            """)
    Page<Employee> findByName(EmployeeQueryParameter parameter, Pageable pageable);


}