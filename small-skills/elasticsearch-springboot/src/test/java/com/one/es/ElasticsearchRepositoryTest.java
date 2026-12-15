package com.one.es;


import com.one.es.dto.EmployeeQueryParameter;
import com.one.es.entity.Employee;
import com.one.es.repository.EmployeeRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * 对于简单的查询适合使用 ElasticsearchRepository
 */
@Slf4j
@SpringBootTest
public class ElasticsearchRepositoryTest {

    @Autowired
    EmployeeRepository employeeRepository;


    @Test
    public void test() {

//        List<Employee> list = employeeRepository.findByName("张三");
//        for (Employee employee:list){
//            log.info(employee.toString());
//        }

        // 使用 CrudRepository 接口中自带的查询方法
        Optional<Employee> e = employeeRepository.findById(2L);
        e.ifPresent(employee -> log.info(String.valueOf(employee)));
    }


    @Test
    public void testDocument() {

        Employee employee = new Employee(10L, "fox666", 1, 32, "长沙麓谷", "java architect");
        //插入文档
        employeeRepository.save(employee);

        //根据id查询
        Optional<Employee> result = employeeRepository.findById(10L);
        result.ifPresent(r -> log.info(String.valueOf(r)));

        //根据name查询
        List<Employee> list = employeeRepository.findByName("fox666");
        if (!list.isEmpty()) {
            log.info(String.valueOf(list.get(0)));
        }
    }


    @Test
    public void testGetByIds() {
        Long[] ids = {1L, 2L, 3L};
        List<Employee> list = employeeRepository.getByIds(Arrays.asList(ids));
        if (!list.isEmpty()) {
            log.info(String.valueOf(list));
        }
    }


    @Test
    public void testFindByAddress() {
        Page<Employee> page = employeeRepository.findByAddress("广州", Pageable.ofSize(3));
//        // 获取分页数据中的Employee列表
        List<Employee> list = page.getContent();
        if (!list.isEmpty()) {
            log.info(String.valueOf(list));
        }

    }


    @Test
    public void testFindByName() {

        Page<Employee> page = employeeRepository.findByName("张三", Pageable.ofSize(3));
        // 获取分页数据中的Employee列表
        List<Employee> list = page.getContent();
        if (!list.isEmpty()) {
            log.info(String.valueOf(list));
        }

    }


    @Test
    public void testFindByName2() {
        EmployeeQueryParameter employeeQueryParameter = new EmployeeQueryParameter("李四");
        Page<Employee> page = employeeRepository.findByName(employeeQueryParameter, Pageable.ofSize(1));
        // 获取分页数据中的Employee列表
        List<Employee> list = page.getContent();
        if (!list.isEmpty()) {
            log.info(String.valueOf(list));
        }

    }
}
