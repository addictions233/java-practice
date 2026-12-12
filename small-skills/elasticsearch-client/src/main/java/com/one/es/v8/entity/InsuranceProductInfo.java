package com.one.es.v8.entity;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 如果你用 Elasticsearch Java API Client（co.elastic.clients:elasticsearch-java），它底层使用 Jackson 处理 JSON：
 * • 在构造 JacksonJsonpMapper 时，传入配置了 PropertyNamingStrategies.SNAKE_CASE 的 ObjectMapper。
 * • 这样序列化发往 ES、反序列化读取 ES 响应时，Java 驼峰属性会自动转成下划线字段
 *
 * @author one
 */
@Data
@AllArgsConstructor
public class InsuranceProductInfo {

    private String id;

    private String productName;

    @JsonProperty("annual_rate")
    private String annualRate;

    private String describe;
}
