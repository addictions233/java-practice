package com.one.js;

import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.Value;

public class GraalPolyglotDemo {
    public static void main(String[] args) {
        try (Context ctx = Context.create("js")) {
            ctx.eval("js", "const calc = (price, rate) => ({ total: price * rate, ok: true });");
            Value res = ctx.getBindings("js").getMember("calc").execute(200, 0.85);
            System.out.println("total=" + res.getMember("total").asDouble());
        }
    }
}
