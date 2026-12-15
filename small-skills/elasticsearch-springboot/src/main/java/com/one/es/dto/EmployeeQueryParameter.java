package com.one.es.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * es 查询入参
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeQueryParameter {

    /**
     * 搜索的关键词
     */
    private String keyword;
}
