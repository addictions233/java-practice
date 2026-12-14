package com.one.es.repository;

import com.one.es.entity.Employee;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * ElasticsearchRepository 是Spring Data Elasticsearch项目中的一个接口，
 * 用于简化对Elasticsearch集群的CRUD操作以及其他高级搜索功能的集成。
 * 这个接口允许开发者通过声明式编程模型来执行数据持久化操作，从而避免直接编写复杂的REST API调用代码。
 */
@Repository
public interface EmployeeRepository extends ElasticsearchRepository<Employee, Long> {

    List<Employee> findByName(String name);

}