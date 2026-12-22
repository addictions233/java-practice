package com.one.nashorn;

import javax.script.*;

public class BindingsTest {

    public static void main(String[] args) throws ScriptException {
        ScriptEngineManager manager = new ScriptEngineManager();
        // 1. 操作 GLOBAL_SCOPE：由 manager 创建的所有引擎（如 Nashorn、Groovy）都能读到这个常量
        manager.put("SYS_NAME", "OrderCenter");

        ScriptEngine engine = manager.getEngineByName("nashorn");

        // 2. 操作 ENGINE_SCOPE：只有当前这个 engine 实例的默认执行能读到（多线程并发写这里会出事故！）
        // 例中如果传入了独立的 localBindings，在纯 Nashorn CompiledScript.eval(localBindings) 模式下，它会完全取代默认的 ENGINE_SCOPE，
        // 因此原本直接 engine.put("taxRate", ...) 的变量在这次隔离执行中是读不到的，必须一并放入 localBindings 或 GLOBAL_SCOPE 中
        engine.put("price", 100.0);
        engine.put("taxRate", 0.06);
        // 避免直接操作默认 ENGINE_SCOPE：在多线程单例复用 ScriptEngine 的架构下，
        // 严禁直接调用 engine.put(...) 或无参的 compiledScript.eval()
        engine.eval("print(SYS_NAME + ': ' + price * (1 + taxRate))");

        // 3. 使用独立的 SimpleBindings：
        // 底层逻辑：在本次 eval 期间，临时创建一个新的 ScriptContext，把传入的 localBindings 设为它的 ENGINE_SCOPE，
        // 同时保留原本的 GLOBAL_SCOPE。执行完即销毁，完全不碰 engine 默认的 ENGINE_SCOPE！
        Bindings localBindings = new SimpleBindings();
        localBindings.put("price", 100.0);
        localBindings.put("taxRate", 0.06);

        engine.eval("print(SYS_NAME + ': ' + price * (1 + taxRate))", localBindings);



    }
}
