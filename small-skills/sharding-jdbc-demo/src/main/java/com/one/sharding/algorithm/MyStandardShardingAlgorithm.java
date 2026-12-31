package com.one.sharding.algorithm;

import org.apache.shardingsphere.sharding.api.sharding.standard.PreciseShardingValue;
import org.apache.shardingsphere.sharding.api.sharding.standard.RangeShardingValue;
import org.apache.shardingsphere.sharding.api.sharding.standard.StandardShardingAlgorithm;

import java.util.Collection;

/**
 * Standard（标准分片）
 * 单分片键（如仅按 order_id）
 * 从 SQL 语句的条件中自动解析
 * 自定义 Java 分片算法需实现对应的 SPI 接口，并在 YAML 中通过 type: CLASS_BASED 引入
 *
 * @author one
 */
public class MyStandardShardingAlgorithm implements StandardShardingAlgorithm<Long> {
    @Override
    public String doSharding(Collection<String> targets, PreciseShardingValue<Long> val) {
        String suffix = String.valueOf(val.getValue() % targets.size());
        return targets.stream().filter(t -> t.endsWith(suffix)).findFirst().orElseThrow(
                () -> new IllegalArgumentException("val is not valid:" + val)
        );
    }

    @Override
    public Collection<String> doSharding(Collection<String> targets, RangeShardingValue<Long> rangeShardingValue) {
        // 范围查询示例：全表扫描，实际可按上下界裁剪目标表
        return targets;
    }
}
