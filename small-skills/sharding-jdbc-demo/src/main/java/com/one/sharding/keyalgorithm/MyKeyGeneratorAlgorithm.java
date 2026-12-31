package com.one.sharding.keyalgorithm;

import org.apache.shardingsphere.infra.algorithm.core.context.AlgorithmSQLContext;
import org.apache.shardingsphere.infra.algorithm.keygen.spi.KeyGenerateAlgorithm;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 自定义的主键生成算法, 需要在SPI中配置加载, 然后才能使用
 * @author one
 */
public class MyKeyGeneratorAlgorithm implements KeyGenerateAlgorithm {

    private AtomicLong atom = new AtomicLong(0);

    private Properties props;

    @Override
    public Collection<? extends Comparable<?>> generateKeys(final AlgorithmSQLContext context, final int keyGenerateCount) {
        Collection<Long> result = new ArrayList<>(keyGenerateCount);
        for (int i = 0; i < keyGenerateCount; i++) {
            LocalDateTime ldt = LocalDateTime.now();
            String timestampS = DateTimeFormatter.ofPattern("HHmmssSSS").format(ldt);
            result.add(Long.parseLong(timestampS + atom.incrementAndGet()));
        }
        return result;
    }

    public String getType() {
        return "MYKEY";
    }
    @Override
    public void init(Properties props) {
        this.props = props;
    }
}
