# ParsesraP — Parser Anti-Parser Generator

A parser anti-parser generator based on Steven J. Beaty's 1990 paper "Using one Grammar to Specify Both Input and Output."

ParsesraP is a palindrome that reflects its core design: one unified grammar specification produces both:
1. **Parser** — consumes input conforming to the grammar
2. **Anti-parser** — produces output guaranteed to conform to the grammar

This implementation generates **Java code only** for clean, readable educational output.

## Quick Start

### Build

```bash
mvn clean package
```

This produces a fat JAR at `target/parsesrap.jar`.

### Usage

```bash
java -jar target/parsesrap.jar \
  --output-dir ./out \
  grammars/acload.parsesrap
```

This generates:
- `out/acload.java` — Java anti-parser classes with state machine enforcement

### Test

```bash
mvn test
```

36 tests verify the lexer, parser, and Java code generator.

## Grammar Format

```
(int) number : integer <> <>
             | e       <> <>

integer : '[0-9]+'
<
  $$ = atoi($1);
>
<
  $1 = malloc(10);
  sprintf($1, "%d", $$);
>
```

**Syntax:**
- `( type )` — optional return type annotation
- `:` — rule definition marker
- `" "` — literal string terminal
- `' '` — regex terminal
- `{ }` — zero-or-more (Kleene star)
- `[ ]` — optional
- `|` — alternative patterns
- `<...>` — first action block (input)
- `<...>` — second action block (output)

## Architecture

### Phases

1. **Phase 1 (Complete)**: IR + Lexer + Parser
   - Grammar lexer tokenizes `.parsesrap` files
   - Recursive-descent parser builds internal representation (IR)
   - Post-parse reference resolution
   - 15 lexer + 14 parser tests

2. **Phase 2 (Complete)**: Java Code Generator
   - Direct Java anti-parser class generation
   - One method per rule position, state machine enforcement
   - 7 unit tests
   - Generates valid, compilable Java

3. **Phase 3 (Complete)**: CLI
   - `Main.java` entry point
   - `--output-dir` flag for output location
   - Generates single `.java` file with all anti-parser classes

### Classes

**IR (Internal Representation)**
- `Grammar`, `Rule`, `Alternative`, `Symbol` (sealed hierarchy)
- `LiteralSymbol`, `RegexSymbol`, `RuleRefSymbol`, `GroupSymbol`
- `ActionPair` — input and output actions

**Parser**
- `GrammarLexer` — tokenizes source, produces `List<Token>`
- `GrammarParser` — recursive descent, builds IR
- Full Unicode + comment support

**Code Generation**
- `JavaCodeGenerator` — generates complete Java anti-parser code
- Writes Java methods with proper indentation and error messages
- Clean, student-readable output

**CLI**
- `Main.java` — command-line entry point
- Reads `.parsesrap` file
- Generates single `.java` output file
- Prints rule count and file location

## Example: acload

See `grammars/acload.parsesrap` for the paper's example grammar (EDIF circuit load values).

Generated output (for each rule):
```java
public class AcloadAntiParser {
    private final Writer output;
    private int state;
    
    public void emitLiteral0() throws IOException {
        if (state != 0) {
            throw new IllegalStateException("Expected state 0...");
        }
        output.write("(");
        state = 1;
    }
    
    public void opt_white_space() throws IOException {
        if (state != 1) {
            throw new IllegalStateException("Expected state 1...");
        }
        Opt_white_spaceAntiParser child = 
            Opt_white_spaceAntiParser.alternative0(output);
        state = 2;
    }
    // ... more methods ...
}
```

## Design Notes

### Anti-Parser State Machine

Each alternative becomes a linear state machine:
- State 0: initial
- State i: after emitting symbol at position i
- State n: done (all symbols emitted)

Calling `emitLiteral0()` when `state != 0` throws `IllegalStateException` with the expected state and debugging hint.

### Action Blocks

Actions (`$$`, `$1`, etc.) are stored as opaque text. The generator:
- Emits them as comments in generated code
- Leaves implementation to the human developer
- Does NOT translate yacc-style semantics to Java

This reflects the educational goal: students see the grammar structure clearly, and fill in language-specific details.

### Naming Conventions

- **Java**: `PascalCase` classes (e.g., `AcloadAntiParser`)
- **Methods**: `camelCase` for symbol methods (e.g., `emitLiteral0()`, `optWhiteSpace()`)
- **Duplicate symbols**: position suffix (e.g., `optWhiteSpace2` for second occurrence of `opt_white_space`)

## Future Enhancements

- **Full parser generation** — recursive-descent parser to consume input
- **Kleene star & optional handling** — nested repetition and skip logic
- **Alternative selection** — factory methods for each rule alternative
- **Self-hosting** — ParsesraP describing its own grammar
- **Better action translation** — optional language-specific transformations

## Testing

Comprehensive TDD test coverage:

```
GrammarLexerTest        15 tests
GrammarParserTest       14 tests
JavaCodeGeneratorTest    7 tests
Total                   36 tests
```

Run: `mvn test`

## Implementation Status

| Component | Status |
|-----------|--------|
| Lexer | ✓ Complete |
| Parser | ✓ Complete |
| IR | ✓ Complete |
| Java anti-parser generator | ✓ Complete |
| Java parser generator | ⚠ Future |
| CLI | ✓ Complete |
| Checkstyle | ✓ Configured |
| Test coverage | ✓ 36 tests |

## Authors

- Implemented 2026 by Claude Code as an educational demo
- Based on S.J. Beaty's 1990s ParsesraP paper

## References

- Beaty, S.J. "Using one Grammar to Specify Both Input and Output"
- Aho, Sethi, Ullman — "Compilers: Principles, Techniques, and Tools" (Dragon Book)
