package edu.msudenver.parsesrap.codegen;

import static org.junit.jupiter.api.Assertions.*;

import edu.msudenver.parsesrap.ir.*;
import java.io.StringWriter;
import java.util.List;
import org.junit.jupiter.api.Test;

class JavaCodeGeneratorTest {
  @Test
  void simpleAntiParser() throws Exception {
    Rule rule = new Rule("foo", null,
        List.of(new Alternative(0, List.of(new LiteralSymbol("bar")), ActionPair.EMPTY)));
    Grammar grammar = new Grammar("test.parsesrap", List.of(rule));

    StringWriter out = new StringWriter();
    JavaCodeGenerator gen = new JavaCodeGenerator(out);
    gen.generate(grammar);

    String result = out.toString();
    assertNotNull(result);
    assertTrue(result.contains("public class FooAntiParser"));
    assertTrue(result.contains("public void emitLiteral0() throws IOException"));
    assertTrue(result.contains("output.write(\"bar\")"));
  }

  @Test
  void multipleRules() throws Exception {
    Rule foo = new Rule("foo", null,
        List.of(new Alternative(0, List.of(new LiteralSymbol("a")), ActionPair.EMPTY)));
    Rule bar = new Rule("bar", null,
        List.of(new Alternative(0, List.of(new LiteralSymbol("b")), ActionPair.EMPTY)));
    Grammar grammar = new Grammar("test.parsesrap", List.of(foo, bar));

    StringWriter out = new StringWriter();
    JavaCodeGenerator gen = new JavaCodeGenerator(out);
    gen.generate(grammar);

    String result = out.toString();
    assertTrue(result.contains("public class FooAntiParser"));
    assertTrue(result.contains("public class BarAntiParser"));
  }

  @Test
  void stateEnforcement() throws Exception {
    Rule rule = new Rule("test", null, List.of(
        new Alternative(0, List.of(new LiteralSymbol("x"), new LiteralSymbol("y")),
            ActionPair.EMPTY)));
    Grammar grammar = new Grammar("test.parsesrap", List.of(rule));

    StringWriter out = new StringWriter();
    JavaCodeGenerator gen = new JavaCodeGenerator(out);
    gen.generate(grammar);

    String result = out.toString();
    assertTrue(result.contains("if (state != 0)"));
    assertTrue(result.contains("if (state != 1)"));
    assertTrue(result.contains("IllegalStateException"));
  }

  @Test
  void factoryMethod() throws Exception {
    Rule rule = new Rule("num", null,
        List.of(new Alternative(0, List.of(new LiteralSymbol("5")), ActionPair.EMPTY)));
    Grammar grammar = new Grammar("test.parsesrap", List.of(rule));

    StringWriter out = new StringWriter();
    JavaCodeGenerator gen = new JavaCodeGenerator(out);
    gen.generate(grammar);

    String result = out.toString();
    assertTrue(result.contains("public static NumAntiParser alternative0(Writer output)"));
    assertTrue(result.contains("return new NumAntiParser(output)"));
  }

  @Test
  void endMethod() throws Exception {
    Rule rule = new Rule("test", null,
        List.of(new Alternative(0, List.of(new LiteralSymbol("x")), ActionPair.EMPTY)));
    Grammar grammar = new Grammar("test.parsesrap", List.of(rule));

    StringWriter out = new StringWriter();
    JavaCodeGenerator gen = new JavaCodeGenerator(out);
    gen.generate(grammar);

    String result = out.toString();
    assertTrue(result.contains("public void end() throws IOException"));
    assertTrue(result.contains("state != 1"));
  }

  @Test
  void headerIncludesImports() throws Exception {
    Rule rule = new Rule("test", null,
        List.of(new Alternative(0, List.of(new LiteralSymbol("x")), ActionPair.EMPTY)));
    Grammar grammar = new Grammar("test.parsesrap", List.of(rule));

    StringWriter out = new StringWriter();
    JavaCodeGenerator gen = new JavaCodeGenerator(out);
    gen.generate(grammar);

    String result = out.toString();
    assertTrue(result.contains("import java.io.IOException"));
    assertTrue(result.contains("import java.io.Writer"));
  }

  @Test
  void ruleReferenceComment() throws Exception {
    Rule bar = new Rule("bar", null,
        List.of(new Alternative(0, List.of(new LiteralSymbol("x")), ActionPair.EMPTY)));
    Rule foo = new Rule("foo", null,
        List.of(new Alternative(0, List.of(new RuleRefSymbol("bar")), ActionPair.EMPTY)));

    foo.getAlternatives().get(0).getSymbols().get(0).accept(new Symbol.SymbolVisitor<Void>() {
      @Override
      public Void visitLiteral(LiteralSymbol sym) {
        return null;
      }

      @Override
      public Void visitRegex(RegexSymbol sym) {
        return null;
      }

      @Override
      public Void visitRuleRef(RuleRefSymbol sym) {
        sym.setResolved(bar);
        return null;
      }

      @Override
      public Void visitGroup(GroupSymbol sym) {
        return null;
      }
    });

    Grammar grammar = new Grammar("test.parsesrap", List.of(foo, bar));

    StringWriter out = new StringWriter();
    JavaCodeGenerator gen = new JavaCodeGenerator(out);
    gen.generate(grammar);

    String result = out.toString();
    assertTrue(result.contains("BarAntiParser"));
  }
}
