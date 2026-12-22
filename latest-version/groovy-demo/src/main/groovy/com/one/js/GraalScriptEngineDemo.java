package com.one.js;

import javax.script.*;

/**
 * GraalJS（首选 / 官方推荐方向）
 * 现代 ES 语法支持最好（ES6+ 及较新规范），
 * 性能和安全沙箱（Context 隔离、资源限制）相对成熟，也支持通过 ScriptEngine 接入。
 * 适合新项目、需要现代 JS 特性或较强隔离能力的场景
 */
public class GraalScriptEngineDemo {
    public static void main(String[] args) throws Exception {
        ScriptEngine engine = new ScriptEngineManager().getEngineByName("graal.js");
        engine.eval("function greet(user) { return 'Hello, ' + user.toUpperCase(); }");
        Object out = ((Invocable) engine).invokeFunction("greet", "jdk21");
        System.out.println(out);
    }
}
