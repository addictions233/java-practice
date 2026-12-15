package com.one.es.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.client.ClientConfiguration;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchConfiguration;

/**
 * 如果我们不想用spring boot的自动配置类, 也可以自己实现配置类配置 es client对象
 */
//@Configuration
public class MyESClientConfig extends ElasticsearchConfiguration {

    @Override
    public ClientConfiguration clientConfiguration() {
        return ClientConfiguration.builder().connectedTo("192.168.65.211:9200").build();
    }
}
