package com.lang;

public class LangError {

    public static class Parse extends RuntimeException {
        public final int line;

        public Parse(int line, String message) {
            super("[line " + line + "] Parse error: " + message);
            this.line = line;
        }
    }

    public static class Runtime extends RuntimeException {
        public final Token token;

        public Runtime(Token token, String message) {
            super("[line " + token.line + "] Runtime error: " + message);
            this.token = token;
        }
    }

    // Used as control-flow signal to unwind the call stack for `prati` (return)
    public static class ReturnSignal extends RuntimeException {
        public final Object value;

        public ReturnSignal(Object value) {
            super(null, null, true, false);
            this.value = value;
        }
    }
}
