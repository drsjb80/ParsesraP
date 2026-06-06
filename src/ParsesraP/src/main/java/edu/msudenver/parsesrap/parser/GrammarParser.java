package edu.msudenver.parsesrap.parser;

import edu.msudenver.parsesrap.ir.*;
import java.util.ArrayList;
import java.util.List;

public final class GrammarParser {
  private final List<Token> tokens;
  private final String sourceFile;
  private int pos;

  public GrammarParser(List<Token> tokens, String sourceFile) {
    this.tokens = tokens;
    this.sourceFile = sourceFile;
    this.pos = 0;
  }

  public Grammar parse() throws ParseException {
    List<Rule> rules = new ArrayList<>();

    while (!check(TokenType.EOF)) {
      rules.add(parseRule());
    }

    Grammar grammar = new Grammar(sourceFile, rules);
    resolveReferences(grammar);
    return grammar;
  }

  private Rule parseRule() throws ParseException {
    String returnType = null;
    if (check(TokenType.LPAREN)) {
      advance();
      returnType = parseReturnType();
      expect(TokenType.RPAREN);
    }

    Token nameToken = expect(TokenType.IDENT);
    String name = nameToken.value();

    expect(TokenType.COLON);

    List<Alternative> alternatives = new ArrayList<>();
    int altIndex = 0;
    alternatives.add(parseAlternative(altIndex));
    altIndex++;

    while (check(TokenType.PIPE)) {
      advance();
      alternatives.add(parseAlternative(altIndex));
      altIndex++;
    }

    return new Rule(name, returnType, alternatives);
  }

  private String parseReturnType() throws ParseException {
    StringBuilder sb = new StringBuilder();

    while (pos < tokens.size() && peek().type() != TokenType.RPAREN) {
      Token token = peek();
      sb.append(token.value());
      if (token.type() == TokenType.IDENT) {
        sb.append(" ");
      }
      pos++;
    }

    String result = sb.toString().trim();
    return result.isEmpty() ? null : result;
  }

  private Alternative parseAlternative(int index) throws ParseException {
    List<Symbol> symbols = parseSymbolList();
    ActionPair actions = parseActionPair();
    return new Alternative(index, symbols, actions);
  }

  private List<Symbol> parseSymbolList() throws ParseException {
    List<Symbol> symbols = new ArrayList<>();

    while (isSymbolStart()) {
      symbols.add(parseSymbol());
    }

    return symbols;
  }

  private boolean isSymbolStart() {
    return check(TokenType.DOUBLE_QUOTE_STR) || check(TokenType.SINGLE_QUOTE_STR)
        || check(TokenType.IDENT) || check(TokenType.LBRACE) || check(TokenType.LBRACKET);
  }

  private Symbol parseSymbol() throws ParseException {
    if (check(TokenType.LBRACE)) {
      advance();
      List<Symbol> body = parseSymbolList();
      expect(TokenType.RBRACE);
      return new GroupSymbol(GroupSymbol.Kind.KLEENE_STAR, body);
    }

    if (check(TokenType.LBRACKET)) {
      advance();
      List<Symbol> body = parseSymbolList();
      expect(TokenType.RBRACKET);
      return new GroupSymbol(GroupSymbol.Kind.OPTIONAL, body);
    }

    if (check(TokenType.DOUBLE_QUOTE_STR)) {
      Token token = advance();
      return new LiteralSymbol(token.value());
    }

    if (check(TokenType.SINGLE_QUOTE_STR)) {
      Token token = advance();
      return new RegexSymbol(token.value());
    }

    if (check(TokenType.IDENT)) {
      Token token = advance();
      return new RuleRefSymbol(token.value());
    }

    throw new ParseException("Expected symbol, got " + peek().type(), peek());
  }

  private ActionPair parseActionPair() throws ParseException {
    if (!check(TokenType.ACTION_BLOCK)) {
      throw new ParseException("Expected action block pair", peek());
    }

    Token firstAction = advance();
    String inputAction = firstAction.value();

    if (!check(TokenType.ACTION_BLOCK)) {
      throw new ParseException("Expected second action block", peek());
    }

    Token secondAction = advance();
    String outputAction = secondAction.value();

    return new ActionPair(inputAction, outputAction);
  }

  private void resolveReferences(Grammar grammar) throws ParseException {
    for (Rule rule : grammar.getRules()) {
      for (Alternative alt : rule.getAlternatives()) {
        resolveSymbolReferences(alt.getSymbols(), grammar);
      }
    }
  }

  private void resolveSymbolReferences(List<Symbol> symbols, Grammar grammar) throws ParseException {
    for (Symbol symbol : symbols) {
      if (symbol instanceof RuleRefSymbol rrs) {
        Rule resolved = grammar.getRule(rrs.getRuleName());
        if (resolved == null) {
          throw new ParseException("Undefined rule: " + rrs.getRuleName(), peek());
        }
        rrs.setResolved(resolved);
      } else if (symbol instanceof GroupSymbol gs) {
        resolveSymbolReferences(gs.getBody(), grammar);
      }
    }
  }

  private Token peek() {
    if (pos >= tokens.size()) {
      return tokens.get(tokens.size() - 1);
    }
    return tokens.get(pos);
  }

  private Token advance() {
    Token token = peek();
    if (pos < tokens.size()) {
      pos++;
    }
    return token;
  }

  private Token expect(TokenType type) throws ParseException {
    if (!check(type)) {
      throw new ParseException("Expected " + type + " but got " + peek().type(), peek());
    }
    return advance();
  }

  private boolean check(TokenType type) {
    return peek().type() == type;
  }
}
