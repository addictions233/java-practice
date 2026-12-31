package com.one.sharding.algorithm;

import org.apache.shardingsphere.sharding.api.sharding.hint.HintShardingAlgorithm;
import org.apache.shardingsphere.sharding.api.sharding.hint.HintShardingValue;

import java.util.ArrayList;
import java.util.Collection;

/**
 * Hint（强制分片算法）
 * SQL 中没有分片字段（如多租户架构中租户信息存放在 ThreadLocal/JWT 中），通过外部注入值强制指定数据库或表。
 * 不解析 SQL，通过代码中的 HintManager 手动指定
 * 无关 SQL 操作符（直接按传入的 Hint 值路由
 *
 * @author one
 */
public class MyHintShardingAlgorithm implements HintShardingAlgorithm<String> {
    @Override
    public Collection<String> doSharding(Collection<String> targets, HintShardingValue<String> val) {
        Collection<String> matched = new ArrayList<>();
        for (String hintVal : val.getValues()) {
            targets.stream().filter(t -> t.endsWith(hintVal)).forEach(matched::add);
        }
        return matched;
    }
}
