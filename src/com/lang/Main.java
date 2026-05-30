package com.lang;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws IOException {
        if (args.length == 1) {
            runFile(args[0]);
        } else if (args.length == 0) {
            runRepl();
        } else {
            System.err.println("Usage: sanscript [script.san]");
            System.exit(1);
        }
    }

    private static void runFile(String path) throws IOException {
        String source = new String(Files.readAllBytes(Paths.get(path)));
        run(source, new Interpreter());
    }

    private static void runRepl() {
        System.out.println("SanScript 1.0 — type your program, Ctrl+D to exit.");
        Scanner sc = new Scanner(System.in);
        Interpreter interp = new Interpreter();
        while (true) {
            System.out.print(">> ");
            if (!sc.hasNextLine()) break;
            run(sc.nextLine(), interp);
        }
        System.out.println("\nNamaste.");
    }

    private static void run(String source, Interpreter interp) {
        try {
            List<Token> tokens = new Lexer(source).scanTokens();
            List<Stmt> stmts   = new Parser(tokens).parse();
            interp.interpret(stmts);
        } catch (LangError.Parse | LangError.Runtime e) {
            System.err.println(e.getMessage());
        }
    }
}
