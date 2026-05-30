# SanScript

**SanScript** is an interpreted programming language built in Java, where all keywords come from **Sanskrit** — one of the world's oldest languages. The name is a blend of *Sanskrit* and *Script*.

It uses a tree-walk interpreter: source text → tokens → AST → execution. Source files use the `.san` extension.

---

## Getting Started

**Requirements:** Java 8 or higher, no external dependencies.

```bash
# Build
find src -name "*.java" | xargs javac -d out

# Run a file
java -cp out com.lang.Main program.san

# REPL
java -cp out com.lang.Main
```

---

## Keywords

| SanScript | Meaning | English equivalent |
|---|---|---|
| `chara` | hold / contain | `let` |
| `vada` | say / speak | `print` |
| `yadi` | if | `if` |
| `anyatha` | otherwise | `else` |
| `yavat` | as long as | `while` |
| `karma` | action / deed | `fun` |
| `prati` | back / return | `return` |
| `satya` | truth / real | `true` |
| `mithya` | false / illusory | `false` |
| `shunya` | void / zero | `nil` |
| `ca` | and | `&&` |
| `va` | or | `\|\|` |
| `na` | not | `!` |

---

## Built-in Functions

| Function | Description |
|---|---|
| `padha()` | Read a line of user input |
| `sankhya(s)` | Length of a string |
| `anka(x)` | Convert string → number |
| `vakya(x)` | Convert anything → string |

---

## Operators

`+` `-` `*` `/` `%` for arithmetic, `==` `!=` `<` `>` `<=` `>=` for comparison, and `+` also concatenates strings.

---

## Quick Examples

```san
// Variables & arithmetic
chara x = 10;
chara y = 3;
vada x + y;     // 13
vada x % y;     // 1
```

```san
// If / else
chara score = 85;
yadi (score >= 90) {
    vada "A";
} anyatha {
    vada "B";
}
```

```san
// While loop
chara i = 1;
yavat (i <= 5) {
    vada i;
    i = i + 1;
}
```

```san
// Recursive function
karma factorial(n) {
    yadi (n <= 1) { prati 1; }
    prati n * factorial(n - 1);
}
vada factorial(6);   // 720
```

```san
// User input
vada "What is your name?";
chara naam = padha();
vada "Namaste, " + naam + "!";
```

---

## Demo Programs

| File | What it shows |
|---|---|
| `fizzbuzz.san` | Loops, conditions, modulo |
| `fibonacci.san` | Recursive functions |
| `greet.san` | User input, built-in functions |

---

## Architecture

```
source.san → Lexer → [Tokens] → Parser → [AST] → Interpreter → output
```

| File | Role |
|---|---|
| `Lexer.java` | Tokenizes source text |
| `Expr.java` / `Stmt.java` | AST node hierarchy (Visitor pattern) |
| `Parser.java` | Recursive-descent parser |
| `Environment.java` | Variable scopes (HashMap + parent chain) |
| `Interpreter.java` | Tree-walk evaluator |
| `LangCallable.java` | Interface for user functions and built-ins |
| `LangFunction.java` | Runtime representation of `karma` functions |
| `LangError.java` | Parse, Runtime, and ReturnSignal exceptions |
| `Main.java` | Entry point and REPL |

---

## VS Code

A syntax highlighting extension for `.san` files is in `~/.vscode/extensions/sanskrit-lang/`. A build task in `.vscode/tasks.json` lets you compile and run the currently open `.san` file with `Ctrl+Shift+B`.
