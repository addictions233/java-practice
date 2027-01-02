package com.one.es.serivce;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import com.one.es.repository.ProductRepository;
import com.one.es.vo.ESRequestParam;
import com.one.es.vo.ESResponseResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.flyway.FlywayDataSource;
import org.springframework.boot.logging.log4j2.EnclosedInSquareBracketsConverter;
import org.springframework.stereotype.Service;

/**
 * 从 Java Rest Client 7.15.0 版本开始，Elasticsearch 官方决定将 RestHighLevelClient 标记为废弃的，
 * 并推荐使用新的 Java API Client，即 ElasticsearchClient.
 *
 * @author one
 */
@Service
public class ProductSearchService {

    /**
     * 使用 java es api client 提供的客户端对象
     */
    @Autowired
    @Qualifier("elasticsearchClient")
    private ElasticsearchClient client;

    @Autowired
    private ProductRepository productRepository;

    public ESResponseResult search(ESRequestParam param) {
        return null;
    }
}
