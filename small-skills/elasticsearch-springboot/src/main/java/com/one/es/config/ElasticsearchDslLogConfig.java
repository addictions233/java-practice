package com.one.es.config;

import org.apache.http.HttpEntity;
import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpRequest;
import org.apache.http.protocol.HttpContext;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.elasticsearch.RestClientBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 配置类打印es执行的DSL语句
 */
@Configuration
public class ElasticsearchDslLogConfig {

    private static final Logger log = LoggerFactory.getLogger(ElasticsearchDslLogConfig.class);

    @Bean
    public RestClientBuilderCustomizer elasticsearchDslLogCustomizer() {
        return builder -> builder.setHttpClientConfigCallback(httpClientBuilder ->
            httpClientBuilder.addInterceptorLast((HttpRequest request, HttpContext context) -> {
                String method = request.getRequestLine().getMethod();
                String uri = request.getRequestLine().getUri();

                if (!(request instanceof HttpEntityEnclosingRequest entityRequest)) {
                    log.info("ES Request => {} {}", method, uri);
                    return;
                }

                HttpEntity entity = entityRequest.getEntity();
                if (entity == null) {
                    log.info("ES Request => {} {}", method, uri);
                    return;
                }

                if (!entity.isRepeatable()) {
                    log.info("ES Request => {} {} (不可重复读取的请求体: {})",
                        method, uri, entity.getClass().getSimpleName());
                    return;
                }

                try {
                    String dsl = EntityUtils.toString(entity, "UTF-8");
                    log.info("ES Request => {} {}\nDSL: {}", method, uri, dsl);
                } catch (Exception e) {
                    log.warn("ES Request => {} {} (DSL解析失败: {})", method, uri, e.getMessage());
                }
            })
        );
    }
}
