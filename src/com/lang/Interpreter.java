package com.lang;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.function.BiFunction;

public class Interpreter implements Expr.Visitor<Object>, Stmt.Visitor<Void> {

    private final Environment globals = new Environment();
    private Environment environment = globals;
    private final Scanner inputScanner = new Scanner(System.in);

    public Interpreter() {
        // padha() — read a line of user input
        globals.define("padha", native0((interp, args) ->
            inputScanner.hasNextLine() ? inputScanner.nextLine() : ""));

        // sankhya(x) — length of a string
        globals.define("sankhya", native1((interp, args) -> {
            Object v = args.get(0);
            if (!(v instanceof String))
                throw new RuntimeException("sankhya() expects a string.");
            return (double) ((String) v).length();
        }));

        // anka(x) — convert string/number to a number
        globals.define("anka", native1((interp, args) -> {
            Object v = args.get(0);
            if (v instanceof Double) return v;
            try {
                return Double.parseDouble(v.toString());
            } catch (NumberFormatException e) {
                throw new RuntimeException("anka() cannot convert '" + v + "' to a number.");
            }
        }));

        // vakya(x) — convert anything to a string
        globals.define("vakya", native1((interp, args) -> interp.stringify(args.get(0))));
    }

    public void interpret(List<Stmt> statements) {
        for (Stmt stmt : statements) execute(stmt);
    }

    // -------------------------------------------------------------------------
    // Statement visitors

    @Override
    public Void visitExpression(Stmt.Expression stmt) {
        evaluate(stmt.expression);
        return null;
    }

    @Override
    public Void visitPrint(Stmt.Print stmt) {
        System.out.println(stringify(evaluate(stmt.expression)));
        return null;
    }

    @Override
    public Void visitLet(Stmt.Let stmt) {
        environment.define(stmt.name.lexeme, evaluate(stmt.initializer));
        return null;
    }

    @Override
    public Void visitBlock(Stmt.Block stmt) {
        executeBlock(stmt.statements, new Environment(environment));
        return null;
    }

    @Override
    public Void visitIf(Stmt.If stmt) {
        if (isTruthy(evaluate(stmt.condition))) {
            execute(stmt.thenBranch);
        } else if (stmt.elseBranch != null) {
            execute(stmt.elseBranch);
        }
        return null;
    }

    @Override
    public Void visitWhile(Stmt.While stmt) {
        while (isTruthy(evaluate(stmt.condition))) {
            execute(stmt.body);
        }
        return null;
    }

    @Override
    public Void visitFun(Stmt.Fun stmt) {
        environment.define(stmt.name.lexeme, new LangFunction(stmt, environment));
        return null;
    }

    @Override
    public Void visitReturn(Stmt.Return stmt) {
        Object value = stmt.value != null ? evaluate(stmt.value) : null;
        throw new LangError.ReturnSignal(value);
    }

    // -------------------------------------------------------------------------
    // Expression visitors

    @Override
    public Object visitLiteral(Expr.Literal expr) {
        return expr.value;
    }

    @Override
    public Object visitGrouping(Expr.Grouping expr) {
        return evaluate(expr.expression);
    }

    @Override
    public Object visitVariable(Expr.Variable expr) {
        return environment.get(expr.name);
    }

    @Override
    public Object visitAssign(Expr.Assign expr) {
        Object value = evaluate(expr.value);
        environment.assign(expr.name, value);
        return value;
    }

    @Override
    public Object visitUnary(Expr.Unary expr) {
        Object right = evaluate(expr.right);
        switch (expr.operator.type) {
            case MINUS:
                checkNumber(expr.operator, right);
                return -(double) right;
            case NA:
                return !isTruthy(right);
        }
        return null;
    }

    @Override
    public Object visitBinary(Expr.Binary expr) {
        Object left  = evaluate(expr.left);
        Object right = evaluate(expr.right);

        switch (expr.operator.type) {
            case PLUS:
                if (left instanceof Double && right instanceof Double)
                    return (double) left + (double) right;
                if (left instanceof String || right instanceof String)
                    return stringify(left) + stringify(right);
                throw new LangError.Runtime(expr.operator, "Operands must be two numbers or at least one string.");
            case MINUS:
                checkNumbers(expr.operator, left, right);
                return (double) left - (double) right;
            case STAR:
                checkNumbers(expr.operator, left, right);
                return (double) left * (double) right;
            case SLASH:
                checkNumbers(expr.operator, left, right);
                if ((double) right == 0) throw new LangError.Runtime(expr.operator, "Division by zero.");
                return (double) left / (double) right;
            case PERCENT:
                checkNumbers(expr.operator, left, right);
                if ((double) right == 0) throw new LangError.Runtime(expr.operator, "Modulo by zero.");
                return (double) left % (double) right;
            case GREATER:
                checkNumbers(expr.operator, left, right);
                return (double) left > (double) right;
            case GREATER_EQUAL:
                checkNumbers(expr.operator, left, right);
                return (double) left >= (double) right;
            case LESS:
                checkNumbers(expr.operator, left, right);
                return (double) left < (double) right;
            case LESS_EQUAL:
                checkNumbers(expr.operator, left, right);
                return (double) left <= (double) right;
            case EQUAL_EQUAL:
                return isEqual(left, right);
            case BANG_EQUAL:
                return !isEqual(left, right);
        }
        return null;
    }

    @Override
    public Object visitLogical(Expr.Logical expr) {
        Object left = evaluate(expr.left);
        if (expr.operator.type == TokenType.VA) {
            if (isTruthy(left)) return left;
        } else {
            if (!isTruthy(left)) return left;
        }
        return evaluate(expr.right);
    }

    @Override
    public Object visitCall(Expr.Call expr) {
        Object callee = evaluate(expr.callee);
        if (!(callee instanceof LangCallable)) {
            throw new LangError.Runtime(expr.paren, "Can only call functions.");
        }
        List<Object> args = new ArrayList<>();
        for (Expr arg : expr.arguments) args.add(evaluate(arg));

        LangCallable fn = (LangCallable) callee;
        if (fn.arity() >= 0 && args.size() != fn.arity()) {
            throw new LangError.Runtime(expr.paren,
                "Expected " + fn.arity() + " argument(s) but got " + args.size() + ".");
        }
        return fn.call(this, args);
    }

    // -------------------------------------------------------------------------
    // Helpers

    void executeBlock(List<Stmt> stmts, Environment local) {
        Environment previous = this.environment;
        try {
            this.environment = local;
            for (Stmt s : stmts) execute(s);
        } finally {
            this.environment = previous;
        }
    }

    private void execute(Stmt stmt)    { stmt.accept(this); }
    private Object evaluate(Expr expr) { return expr.accept(this); }

    private boolean isTruthy(Object value) {
        if (value == null) return false;
        if (value instanceof Boolean) return (boolean) value;
        return true;
    }

    private boolean isEqual(Object a, Object b) {
        if (a == null && b == null) return true;
        if (a == null) return false;
        return a.equals(b);
    }

    private void checkNumber(Token op, Object val) {
        if (!(val instanceof Double))
            throw new LangError.Runtime(op, "Operand must be a number.");
    }

    private void checkNumbers(Token op, Object left, Object right) {
        if (!(left instanceof Double) || !(right instanceof Double))
            throw new LangError.Runtime(op, "Operands must be numbers.");
    }

    String stringify(Object value) {
        if (value == null) return "shunya";
        if (value instanceof Double) {
            String text = value.toString();
            if (text.endsWith(".0")) text = text.substring(0, text.length() - 2);
            return text;
        }
        if (value instanceof Boolean) return (boolean) value ? "satya" : "mithya";
        return value.toString();
    }

    // Helpers for defining native functions with fixed arity
    private LangCallable native0(BiFunction<Interpreter, List<Object>, Object> fn) {
        return new LangCallable() {
            @Override public int arity() { return 0; }
            @Override public Object call(Interpreter i, List<Object> a) { return fn.apply(i, a); }
        };
    }

    private LangCallable native1(BiFunction<Interpreter, List<Object>, Object> fn) {
        return new LangCallable() {
            @Override public int arity() { return 1; }
            @Override public Object call(Interpreter i, List<Object> a) { return fn.apply(i, a); }
        };
    }
}
