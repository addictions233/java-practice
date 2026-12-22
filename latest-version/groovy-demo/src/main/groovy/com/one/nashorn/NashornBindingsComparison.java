package com.one.nashorn;

import javax.script.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class NashornBindingsComparison {

    private static final ScriptEngine ENGINE = new ScriptEngineManager().getEngineByName("nashorn");
    private static final CompiledScript COMPILED_SCRIPT;

    static {
        try {
            // 业务规则：如果 isVip 为 true，最终价格打 5 折，否则原价
            // 注意：故意在脚本中引入一个未加 var 声明的临时变量 tempRate（常见不良习惯）
            String script =
                    "if (isVip) {" +
                    "    tempRate = 0.5;" +
                    "} else {" +
                    "    tempRate = 1.0;" +
                    "}" +
                    "price * tempRate;";
            COMPILED_SCRIPT = ((Compilable) ENGINE).compile(script);
        } catch (ScriptException e) {
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== 1. 运行反面案例 (共用 ENGINE_SCOPE + 混合数据类型) ===");
        runBadCase();

        System.out.println("\n=== 2. 运行正面案例 (独立 SimpleBindings + 统一数据类型) ===");
        runGoodCase();
    }

    /**
     * ❌ 反面案例：
     * 1. 所有线程直接向引擎默认的 ENGINE_SCOPE 读写变量，导致全局 Global 属性表频繁并发修改与锁争用。
     * 2. 偶数线程传 Integer，奇数线程传 Double，导致底层 CallSite 不断失效并加锁重链接。
     * 3. 线程间互相覆盖变量，直接算出错误金额。
     */
    private static void runBadCase() throws InterruptedException {
        int threadCount = 50;
        ExecutorService pool = Executors.newFixedThreadPool(10);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger errorCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            pool.submit(() -> {
                try {
                    boolean isVip = (index % 2 == 0);
                    double expected;

                    //	在高并发下，多线程交替传入不同类型或不同结构的 Bindings，会导致 CallSite 陷入“链接 -> 失效 -> 加锁重链接”的死循环。
                    //	体现在堆栈上，就是大量线程阻塞在 jdk.nashorn.internal.runtime.linker 相关方法上，CPU 飙升但业务吞吐量骤降。
                    // 致命错误 1：直接操作全局 ENGINE_SCOPE
                    if (isVip) {
                        // 致命错误 2：传入 Integer 类型
                        ENGINE.put("price", 100);
                        ENGINE.put("isVip", true);
                        expected = 50.0;
                    } else {
                        // 致命错误 2：传入 Double 类型，破坏 CallSite 单态缓存
                        ENGINE.put("price", 100.0);
                        ENGINE.put("isVip", false);
                        expected = 100.0;
                    }

                    // 执行时未传独立 Bindings，默认读写全局 ENGINE_SCOPE
                    Object result = COMPILED_SCRIPT.eval();
                    double actual = ((Number) result).doubleValue();

                    if (Double.compare(actual, expected) != 0) {
                        errorCount.incrementAndGet();
                    }
                } catch (Exception e) {
                    errorCount.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        pool.shutdown();
        System.out.println("反面案例完成 -> 总请求: " + threadCount + ", 计算错误/异常次数: " + errorCount.get());
    }

    /**
     * ✅ 正面案例：
     * 1. 每次执行创建独立的 SimpleBindings，局部变量（包括未声明的 tempRate）完全隔离在当前上下文中。
     * 2. 保持固定的 Key 集合，且统一数值类型为 Double，让 Nashorn 内联缓存（CallSite）始终高速命中。
     */
    private static void runGoodCase() throws InterruptedException {
        int threadCount = 50;
        ExecutorService pool = Executors.newFixedThreadPool(10);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger errorCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            pool.submit(() -> {
                try {
                    boolean isVip = (index % 2 == 0);
                    double expected = isVip ? 50.0 : 100.0;

                    // 正确做法 1：每次请求实例化独立的 SimpleBindings
                    Bindings bindings = new SimpleBindings();

                    // 正确做法 2：固定 Key 结构，统一转换为 Double，避免触发 CallSite 重链接锁
                    bindings.put("price", 100.0);
                    bindings.put("isVip", isVip);

                    // 传入独立的局部作用域执行
                    Object result = COMPILED_SCRIPT.eval(bindings);
                    double actual = ((Number) result).doubleValue();

                    if (Double.compare(actual, expected) != 0) {
                        errorCount.incrementAndGet();
                    }
                } catch (Exception e) {
                    errorCount.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        pool.shutdown();
        System.out.println("正面案例完成 -> 总请求: " + threadCount + ", 计算错误/异常次数: " + errorCount.get());
    }
}
