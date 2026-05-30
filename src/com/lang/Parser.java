package com.lang;

import java.util.ArrayList;
import java.util.List;

public class Parser {
    private final List<Token> tokens;
    private int current = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public List<Stmt> parse() {
        List<Stmt> statements = new ArrayList<>();
        while (!isAtEnd()) {
            statements.add(statement());
        }
        return statements;
    }

    // -------------------------------------------------------------------------
    // Statements

    private Stmt statement() {
        if (match(TokenType.CHARA)) return charaDecl();
        if (match(TokenType.VADA))  return vadaStmt();
        if (match(TokenType.YADI))  return yadiStmt();
        if (match(TokenType.YAVAT)) return yavatStmt();
        if (match(TokenType.KARMA)) return karmaDecl();
        if (match(TokenType.PRATI)) return pratiStmt();
        if (match(TokenType.LBRACE)) return new Stmt.Block(block());
        return exprStmt();
    }

    private Stmt charaDecl() {
        Token name = consume(TokenType.IDENTIFIER, "Expected variable name after 'chara'.");
        consume(TokenType.EQUAL, "Expected '=' after variable name.");
        Expr init = expression();
        consume(TokenType.SEMICOLON, "Expected ';' after variable declaration.");
        return new Stmt.Let(name, init);
    }

    private Stmt vadaStmt() {
        Expr value = expression();
        consume(TokenType.SEMICOLON, "Expected ';' after 'vada' expression.");
        return new Stmt.Print(value);
    }

    private Stmt yadiStmt() {
        consume(TokenType.LPAREN, "Expected '(' after 'yadi'.");
        Expr condition = expression();
        consume(TokenType.RPAREN, "Expected ')' after condition.");
        consume(TokenType.LBRACE, "Expected '{' before 'yadi' body.");
        Stmt thenBranch = new Stmt.Block(block());
        Stmt elseBranch = null;
        if (match(TokenType.ANYATHA)) {
            consume(TokenType.LBRACE, "Expected '{' after 'anyatha'.");
            elseBranch = new Stmt.Block(block());
        }
        return new Stmt.If(condition, thenBranch, elseBranch);
    }

    private Stmt yavatStmt() {
        consume(TokenType.LPAREN, "Expected '(' after 'yavat'.");
        Expr condition = expression();
        consume(TokenType.RPAREN, "Expected ')' after condition.");
        consume(TokenType.LBRACE, "Expected '{' before 'yavat' body.");
        Stmt body = new Stmt.Block(block());
        return new Stmt.While(condition, body);
    }

    private Stmt karmaDecl() {
        Token name = consume(TokenType.IDENTIFIER, "Expected function name after 'karma'.");
        consume(TokenType.LPAREN, "Expected '(' after function name.");
        List<Token> params = new ArrayList<>();
        if (!check(TokenType.RPAREN)) {
            do {
                if (params.size() >= 255) throw error(peek(), "Cannot have more than 255 parameters.");
                params.add(consume(TokenType.IDENTIFIER, "Expected parameter name."));
            } while (match(TokenType.COMMA));
        }
        consume(TokenType.RPAREN, "Expected ')' after parameters.");
        consume(TokenType.LBRACE, "Expected '{' before function body.");
        List<Stmt> body = block();
        return new Stmt.Fun(name, params, body);
    }

    private Stmt pratiStmt() {
        Token keyword = previous();
        Expr value = null;
        if (!check(TokenType.SEMICOLON)) {
            value = expression();
        }
        consume(TokenType.SEMICOLON, "Expected ';' after 'prati' value.");
        return new Stmt.Return(keyword, value);
    }

    private List<Stmt> block() {
        List<Stmt> stmts = new ArrayList<>();
        while (!check(TokenType.RBRACE) && !isAtEnd()) {
            stmts.add(statement());
        }
        consume(TokenType.RBRACE, "Expected '}' after block.");
        return stmts;
    }

    private Stmt exprStmt() {
        Expr expr = expression();
        consume(TokenType.SEMICOLON, "Expected ';' after expression.");
        return new Stmt.Expression(expr);
    }

    // -------------------------------------------------------------------------
    // Expressions (recursive descent, low to high precedence)

    private Expr expression() {
        return assignment();
    }

    private Expr assignment() {
        Expr expr = logicOr();
        if (match(TokenType.EQUAL)) {
            Token equals = previous();
            Expr value = assignment();
            if (expr instanceof Expr.Variable) {
                return new Expr.Assign(((Expr.Variable) expr).name, value);
            }
            throw error(equals, "Invalid assignment target.");
        }
        return expr;
    }

    private Expr logicOr() {
        Expr expr = logicAnd();
        while (match(TokenType.VA)) {
            Token op = previous();
            expr = new Expr.Logical(expr, op, logicAnd());
        }
        return expr;
    }

    private Expr logicAnd() {
        Expr expr = equality();
        while (match(TokenType.CA)) {
            Token op = previous();
            expr = new Expr.Logical(expr, op, equality());
        }
        return expr;
    }

    private Expr equality() {
        Expr expr = comparison();
        while (match(TokenType.BANG_EQUAL, TokenType.EQUAL_EQUAL)) {
            expr = new Expr.Binary(expr, previous(), comparison());
        }
        return expr;
    }

    private Expr comparison() {
        Expr expr = term();
        while (match(TokenType.LESS, TokenType.LESS_EQUAL, TokenType.GREATER, TokenType.GREATER_EQUAL)) {
            expr = new Expr.Binary(expr, previous(), term());
        }
        return expr;
    }

    private Expr term() {
        Expr expr = factor();
        while (match(TokenType.PLUS, TokenType.MINUS)) {
            expr = new Expr.Binary(expr, previous(), factor());
        }
        return expr;
    }

    private Expr factor() {
        Expr expr = unary();
        while (match(TokenType.STAR, TokenType.SLASH, TokenType.PERCENT)) {
            expr = new Expr.Binary(expr, previous(), unary());
        }
        return expr;
    }

    private Expr unary() {
        if (match(TokenType.NA, TokenType.MINUS)) {
            return new Expr.Unary(previous(), unary());
        }
        return call();
    }

    private Expr call() {
        Expr expr = primary();
        while (match(TokenType.LPAREN)) {
            List<Expr> args = new ArrayList<>();
            if (!check(TokenType.RPAREN)) {
                do {
                    if (args.size() >= 255) throw error(peek(), "Cannot have more than 255 arguments.");
                    args.add(expression());
                } while (match(TokenType.COMMA));
            }
            Token paren = consume(TokenType.RPAREN, "Expected ')' after arguments.");
            expr = new Expr.Call(expr, paren, args);
        }
        return expr;
    }

    private Expr primary() {
        if (match(TokenType.SATYA))  return new Expr.Literal(true);
        if (match(TokenType.MITHYA)) return new Expr.Literal(false);
        if (match(TokenType.SHUNYA)) return new Expr.Literal(null);
        if (match(TokenType.NUMBER, TokenType.STRING)) return new Expr.Literal(previous().literal);
        if (match(TokenType.IDENTIFIER)) return new Expr.Variable(previous());
        if (match(TokenType.LPAREN)) {
            Expr expr = expression();
            consume(TokenType.RPAREN, "Expected ')' after expression.");
            return new Expr.Grouping(expr);
        }
        throw error(peek(), "Expected expression.");
    }

    // -------------------------------------------------------------------------
    // Helpers

    private boolean match(TokenType... types) {
        for (TokenType type : types) {
            if (check(type)) { advance(); return true; }
        }
        return false;
    }

    private boolean check(TokenType type) {
        return !isAtEnd() && peek().type == type;
    }

    private Token advance() {
        if (!isAtEnd()) current++;
        return previous();
    }

    private Token consume(TokenType type, String message) {
        if (check(type)) return advance();
        throw error(peek(), message);
    }

    private LangError.Parse error(Token token, String message) {
        String where = token.type == TokenType.EOF ? "end of file" : "'" + token.lexeme + "'";
        return new LangError.Parse(token.line, "At " + where + ": " + message);
    }

    private boolean isAtEnd() { return peek().type == TokenType.EOF; }
    private Token peek()      { return tokens.get(current); }
    private Token previous()  { return tokens.get(current - 1); }
}
