package com.lang;

import java.util.List;

public abstract class Expr {

    public interface Visitor<R> {
        R visitBinary(Binary expr);
        R visitUnary(Unary expr);
        R visitLiteral(Literal expr);
        R visitGrouping(Grouping expr);
        R visitVariable(Variable expr);
        R visitAssign(Assign expr);
        R visitLogical(Logical expr);
        R visitCall(Call expr);
    }

    public abstract <R> R accept(Visitor<R> visitor);

    // -------------------------------------------------------------------------

    public static class Binary extends Expr {
        public final Expr left;
        public final Token operator;
        public final Expr right;

        public Binary(Expr left, Token operator, Expr right) {
            this.left = left; this.operator = operator; this.right = right;
        }

        @Override public <R> R accept(Visitor<R> v) { return v.visitBinary(this); }
    }

    public static class Unary extends Expr {
        public final Token operator;
        public final Expr right;

        public Unary(Token operator, Expr right) {
            this.operator = operator; this.right = right;
        }

        @Override public <R> R accept(Visitor<R> v) { return v.visitUnary(this); }
    }

    public static class Literal extends Expr {
        public final Object value;  // Double, String, Boolean, or null

        public Literal(Object value) { this.value = value; }

        @Override public <R> R accept(Visitor<R> v) { return v.visitLiteral(this); }
    }

    public static class Grouping extends Expr {
        public final Expr expression;

        public Grouping(Expr expression) { this.expression = expression; }

        @Override public <R> R accept(Visitor<R> v) { return v.visitGrouping(this); }
    }

    public static class Variable extends Expr {
        public final Token name;

        public Variable(Token name) { this.name = name; }

        @Override public <R> R accept(Visitor<R> v) { return v.visitVariable(this); }
    }

    public static class Assign extends Expr {
        public final Token name;
        public final Expr value;

        public Assign(Token name, Expr value) {
            this.name = name; this.value = value;
        }

        @Override public <R> R accept(Visitor<R> v) { return v.visitAssign(this); }
    }

    public static class Logical extends Expr {
        public final Expr left;
        public final Token operator;  // CA or VA
        public final Expr right;

        public Logical(Expr left, Token operator, Expr right) {
            this.left = left; this.operator = operator; this.right = right;
        }

        @Override public <R> R accept(Visitor<R> v) { return v.visitLogical(this); }
    }

    public static class Call extends Expr {
        public final Expr callee;
        public final Token paren;  // closing paren, used for error reporting
        public final List<Expr> arguments;

        public Call(Expr callee, Token paren, List<Expr> arguments) {
            this.callee = callee; this.paren = paren; this.arguments = arguments;
        }

        @Override public <R> R accept(Visitor<R> v) { return v.visitCall(this); }
    }
}
