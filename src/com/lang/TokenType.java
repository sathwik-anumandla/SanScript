package com.lang;

public enum TokenType {
    // Single-character tokens
    PLUS, MINUS, STAR, SLASH, PERCENT,
    LPAREN, RPAREN, LBRACE, RBRACE,
    SEMICOLON, COMMA, EQUAL,

    // One or two character tokens
    BANG, BANG_EQUAL,
    EQUAL_EQUAL,
    LESS, LESS_EQUAL,
    GREATER, GREATER_EQUAL,

    // Literals
    IDENTIFIER, STRING, NUMBER,

    // Keywords
    CHARA,   // let
    VADA,    // print
    YADI,    // if
    ANYATHA, // else
    YAVAT,   // while
    SATYA,   // true
    MITHYA,  // false
    SHUNYA,  // nil
    KARMA,   // fun
    PRATI,   // return
    CA,      // and
    VA,      // or
    NA,      // not

    EOF
}
