package com.lang;

import java.util.List;

public class LangFunction implements LangCallable {
    private final Stmt.Fun declaration;
    private final Environment closure;

    public LangFunction(Stmt.Fun declaration, Environment closure) {
        this.declaration = declaration;
        this.closure = closure;
    }

    public int arity() {
        return declaration.params.size();
    }

    public Object call(Interpreter interpreter, List<Object> args) {
        Environment local = new Environment(closure);
        for (int i = 0; i < declaration.params.size(); i++) {
            local.define(declaration.params.get(i).lexeme, args.get(i));
        }
        try {
            interpreter.executeBlock(declaration.body, local);
        } catch (LangError.ReturnSignal r) {
            return r.value;
        }
        return null;
    }

    @Override
    public String toString() {
        return "<karma " + declaration.name.lexeme + ">";
    }
}
