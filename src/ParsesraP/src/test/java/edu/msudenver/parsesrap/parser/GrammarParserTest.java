package edu.msudenver.parsesrap.parser;

import static org.junit.jupiter.api.Assertions.*;

import edu.msudenver.parsesrap.ir.*;
import java.util.List;
import org.junit.jupiter.api.Test;

class GrammarParserTest {
  private Grammar parseGrammar(String source) throws LexerException, ParseException {
    GrammarLexer lexer = new GrammarLexer(source);
    List<Token> tokens = lexer.tokenize();
    GrammarParser parser = new GrammarParser(tokens, "test.parsesrap");
    return parser.parse();
  }

  @Test
  void simpleLiteralRule() throws LexerException, ParseException {
    String source = "foo : \"bar\" <> <>";
    Grammar grammar = parseGrammar(source);

    assertEquals(1, grammar.getRules().size());
    Rule rule = grammar.getRules().get(0);
    assertEquals("foo", rule.getName());
    assertNull(rule.getReturnType());
    assertEquals(1, rule.getAlternatives().size());

    Alternative alt = rule.getAlternatives().get(0);
    assertEquals(1, alt.getSymbols().size());
    Symbol sym = alt.getSymbols().get(0);
    assertTrue(sym instanceof LiteralSymbol);
    assertEquals("bar", ((LiteralSymbol) sym).getText());
  }

  @Test
  void ruleWithReturnType() throws LexerException, ParseException {
    String source = "(int) foo : \"bar\" <> <>";
    Grammar grammar = parseGrammar(source);

    Rule rule = grammar.getRules().get(0);
    assertEquals("int", rule.getReturnType());
    assertTrue(rule.hasReturnType());
  }

  @Test
  void ruleWithPointerReturnType() throws LexerException, ParseException {
    String source = "(int *) foo : \"bar\" <> <>";
    Grammar grammar = parseGrammar(source);

    Rule rule = grammar.getRules().get(0);
    assertEquals("int *", rule.getReturnType());
  }

  @Test
  void regexSymbol() throws LexerException, ParseException {
    String source = "num : '[0-9]+' <> <>";
    Grammar grammar = parseGrammar(source);

    Alternative alt = grammar.getRules().get(0).getAlternatives().get(0);
    Symbol sym = alt.getSymbols().get(0);
    assertTrue(sym instanceof RegexSymbol);
    assertEquals("[0-9]+", ((RegexSymbol) sym).getPattern());
  }

  @Test
  void ruleReference() throws LexerException, ParseException {
    String source = "foo : bar <> <> bar : \"x\" <> <>";
    Grammar grammar = parseGrammar(source);

    Alternative fooAlt = grammar.getRules().get(0).getAlternatives().get(0);
    Symbol fooSym = fooAlt.getSymbols().get(0);
    assertTrue(fooSym instanceof RuleRefSymbol);
    assertEquals("bar", ((RuleRefSymbol) fooSym).getRuleName());

    assertNotNull(((RuleRefSymbol) fooSym).getResolved());
    assertEquals("bar", ((RuleRefSymbol) fooSym).getResolved().getName());
  }

  @Test
  void kleeneStar() throws LexerException, ParseException {
    String source = "foo : { \"a\" } <> <>";
    Grammar grammar = parseGrammar(source);

    Alternative alt = grammar.getRules().get(0).getAlternatives().get(0);
    Symbol sym = alt.getSymbols().get(0);
    assertTrue(sym instanceof GroupSymbol);

    GroupSymbol group = (GroupSymbol) sym;
    assertEquals(GroupSymbol.Kind.KLEENE_STAR, group.getKind());
    assertEquals(1, group.getBody().size());
  }

  @Test
  void optional() throws LexerException, ParseException {
    String source = "foo : [ \"a\" ] <> <>";
    Grammar grammar = parseGrammar(source);

    Alternative alt = grammar.getRules().get(0).getAlternatives().get(0);
    Symbol sym = alt.getSymbols().get(0);
    assertTrue(sym instanceof GroupSymbol);

    GroupSymbol group = (GroupSymbol) sym;
    assertEquals(GroupSymbol.Kind.OPTIONAL, group.getKind());
  }

  @Test
  void multipleAlternatives() throws LexerException, ParseException {
    String source = "foo : \"a\" <> <> | \"b\" <> <>";
    Grammar grammar = parseGrammar(source);

    Rule rule = grammar.getRules().get(0);
    assertEquals(2, rule.getAlternatives().size());

    assertEquals(0, rule.getAlternatives().get(0).getIndex());
    assertEquals(1, rule.getAlternatives().get(1).getIndex());
  }

  @Test
  void nonEmptyAction() throws LexerException, ParseException {
    String source = "foo : \"bar\" < input_action > < output_action >";
    Grammar grammar = parseGrammar(source);

    Alternative alt = grammar.getRules().get(0).getAlternatives().get(0);
    ActionPair actions = alt.getActions();
    assertEquals(" input_action ", actions.inputAction());
    assertEquals(" output_action ", actions.outputAction());
  }

  @Test
  void undefinedRuleReference() throws LexerException {
    String source = "foo : undefined <> <>";
    GrammarLexer lexer = new GrammarLexer(source);
    List<Token> tokens = lexer.tokenize();
    GrammarParser parser = new GrammarParser(tokens, "test.parsesrap");

    assertThrows(ParseException.class, parser::parse);
  }

  @Test
  void complexGrammar() throws LexerException, ParseException {
    String source = """
        (int *) acload : "(" opt_white_space "acload" white_space minomax opt_white_space ")" <> <>
        (int) minomax : number number number <> <>
        (int) number : integer <> <> | e <> <>
        integer : '[0-9]+' <> <>
        e : "(" ")" <> <>
        opt_white_space : [ white_space ] <> <>
        white_space : '[ \\t\\n]' <> <>
        """;

    Grammar grammar = parseGrammar(source);

    assertEquals(7, grammar.getRules().size());
    assertEquals("acload", grammar.getRules().get(0).getName());
    assertEquals("int *", grammar.getRules().get(0).getReturnType());
    assertEquals(2, grammar.getRules().get(2).getAlternatives().size());
  }

  @Test
  void emptySymbolListBetweenAlternatives() throws LexerException, ParseException {
    String source = "foo : \"a\" <> <> | \"b\" <> <>";
    Grammar grammar = parseGrammar(source);

    Rule rule = grammar.getRules().get(0);
    assertEquals(2, rule.getAlternatives().size());
    assertEquals(1, rule.getAlternatives().get(0).getSymbols().size());
    assertEquals(1, rule.getAlternatives().get(1).getSymbols().size());
  }

  @Test
  void nestedGroups() throws LexerException, ParseException {
    String source = "foo : { [ \"a\" ] } <> <>";
    Grammar grammar = parseGrammar(source);

    Alternative alt = grammar.getRules().get(0).getAlternatives().get(0);
    Symbol outer = alt.getSymbols().get(0);
    assertTrue(outer instanceof GroupSymbol);
    assertEquals(GroupSymbol.Kind.KLEENE_STAR, ((GroupSymbol) outer).getKind());

    Symbol inner = ((GroupSymbol) outer).getBody().get(0);
    assertTrue(inner instanceof GroupSymbol);
    assertEquals(GroupSymbol.Kind.OPTIONAL, ((GroupSymbol) inner).getKind());
  }

  @Test
  void multipleSymbolsInPattern() throws LexerException, ParseException {
    String source = "foo : \"a\" \"b\" \"c\" <> <>";
    Grammar grammar = parseGrammar(source);

    Alternative alt = grammar.getRules().get(0).getAlternatives().get(0);
    assertEquals(3, alt.getSymbols().size());
  }
}
