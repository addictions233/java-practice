package com.one.nashorn;


import org.openjdk.nashorn.api.scripting.ClassFilter;
import org.openjdk.nashorn.api.scripting.NashornScriptEngineFactory;

import javax.script.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;
import java.util.concurrent.*;

public class NashornExecutor {

    // 1. 优化点一：全局单例复用 ScriptEngine，避免重复初始化和频繁 GC
    private static final ScriptEngine ENGINE;

    // 2. 优化点二：使用线程安全的缓存保存预编译后的 CompiledScript，避免重复词法/语法解析和 JIT 飙升
    // 生产环境建议使用 Caffeine 或 Guava Cache 设置最大容量，防止动态脚本无限增长导致 Metaspace OOM
    private static final ConcurrentHashMap<String, CompiledScript> SCRIPT_CACHE = new ConcurrentHashMap<>();

    // 3. 优化点四：使用固定大小的线程池配合 Future 实现脚本执行超时中断，防止死循环打满 CPU
    private static final ExecutorService SCRIPT_POOL = new ThreadPoolExecutor(
            4, 16, 60L, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(200),
            r -> {
                Thread t = new Thread(r, "nashorn-exec-worker");
                t.setDaemon(true);
                return t;
            },
            new ThreadPoolExecutor.AbortPolicy()
    );

    static {
        // 使用 NashornScriptEngineFactory 可以传入安全策略（ClassFilter）和启动参数
        NashornScriptEngineFactory factory = new NashornScriptEngineFactory();
        // 禁止脚本在 JS 中直接访问 Java 危险类（如 System.exit, Runtime.exec 等）
        ClassFilter safeFilter = className -> false;
        ENGINE = factory.getScriptEngine(safeFilter);
    }

    /**
     * 执行 JS 脚本（带预编译缓存与超时控制）
     *
     * @param script    纯粹的 JS 逻辑代码（严禁直接拼接动态业务参数）
     * @param params    通过 Bindings 传入的动态参数
     * @param timeoutMs 最大允许执行时间（毫秒）
     * @return 脚本执行结果
     */
    public static Object execute(String script, Map<String, Object> params, long timeoutMs) throws Exception {
        // 计算脚本内容的摘要作为缓存 Key
        String scriptKey = md5(script);

        // 获取或预编译脚本（原子操作，防止并发重复编译）
        CompiledScript compiledScript = SCRIPT_CACHE.computeIfAbsent(scriptKey, k -> {
            try {
                return ((Compilable) ENGINE).compile(script);
            } catch (ScriptException e) {
                throw new RuntimeException("JS 脚本语法编译失败", e);
            }
        });

        // 提交到独立线程池执行，严格控制超时
        Future<Object> future = SCRIPT_POOL.submit(() -> {
            // 4. 优化点三：每次执行创建独立的 SimpleBindings 局部变量作用域
            // 彻底避免多线程共享全局作用域引发的锁竞争与状态污染
            Bindings bindings = new SimpleBindings();
            if (params != null && !params.isEmpty()) {
                bindings.putAll(params);
            }
            return compiledScript.eval(bindings);
        });

        try {
            return future.get(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            // 触发超时后尝试中断线程（注：对纯死循环需结合字节码插桩或安全沙箱彻底阻断）
            future.cancel(true);
            throw new TimeoutException("JS 脚本执行超时（>" + timeoutMs + "ms），已终止任务以保护 CPU");
        } catch (ExecutionException e) {
            throw (Exception) e.getCause();
        }
    }

    private static String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return String.valueOf(input.hashCode());
        }
    }

    // ==================== 使用示例 ====================
    public static void main(String[] args) throws Exception {
        // 优化点五：脚本模板固定不变，变量通过占位符名称从 Bindings 读取，绝不拼接字符串！
        String ruleScript = 
                "function calculate(price, discount, isVip) {" +
                "   var finalPrice = price * discount;" +
                "   if (isVip) {" +
                "       finalPrice = finalPrice - 20;" +
                "   }" +
                "   return finalPrice > 0 ? finalPrice : 0;" +
                "}" +
                "calculate(price, discount, isVip);"; // 最后一行作为返回值

        // 模拟业务请求参数（保持数据类型稳定，例如 price 始终传 Double）
        Map<String, Object> params = new ConcurrentHashMap<>();
        params.put("price", 200.0);
        params.put("discount", 0.8);
        params.put("isVip", true);

        // 执行脚本，限制 100 毫秒内必须返回
        Object result = NashornExecutor.execute(ruleScript, params, 100);
        System.out.println("计算结果: " + result); // 输出: 140.0
        
        SCRIPT_POOL.shutdown();
    }
}
