package edu.msudenver.parsesrap.parser;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class GrammarLexerTest {
  @Test
  void singleCharTokens() throws LexerException {
    GrammarLexer lexer = new GrammarLexer("( ) { } [ ] : |");
    List<Token> tokens = lexer.tokenize();

    assertEquals(9, tokens.size());
    assertEquals(TokenType.LPAREN, tokens.get(0).type());
    assertEquals(TokenType.RPAREN, tokens.get(1).type());
    assertEquals(TokenType.LBRACE, tokens.get(2).type());
    assertEquals(TokenType.RBRACE, tokens.get(3).type());
    assertEquals(TokenType.LBRACKET, tokens.get(4).type());
    assertEquals(TokenType.RBRACKET, tokens.get(5).type());
    assertEquals(TokenType.COLON, tokens.get(6).type());
    assertEquals(TokenType.PIPE, tokens.get(7).type());
    assertEquals(TokenType.EOF, tokens.get(8).type());
  }

  @Test
  void doubleQuotedString() throws LexerException {
    GrammarLexer lexer = new GrammarLexer("\"hello world\"");
    List<Token> tokens = lexer.tokenize();

    assertEquals(2, tokens.size());
    assertEquals(TokenType.DOUBLE_QUOTE_STR, tokens.get(0).type());
    assertEquals("hello world", tokens.get(0).value());
  }

  @Test
  void singleQuotedString() throws LexerException {
    GrammarLexer lexer = new GrammarLexer("'[0-9]+'");
    List<Token> tokens = lexer.tokenize();

    assertEquals(2, tokens.size());
    assertEquals(TokenType.SINGLE_QUOTE_STR, tokens.get(0).type());
    assertEquals("[0-9]+", tokens.get(0).value());
  }

  @Test
  void emptyActionBlock() throws LexerException {
    GrammarLexer lexer = new GrammarLexer("<>");
    List<Token> tokens = lexer.tokenize();

    assertEquals(2, tokens.size());
    assertEquals(TokenType.ACTION_BLOCK, tokens.get(0).type());
    assertEquals("", tokens.get(0).value());
  }

  @Test
  void nonEmptyActionBlock() throws LexerException {
    GrammarLexer lexer = new GrammarLexer("< $$ = $1; >");
    List<Token> tokens = lexer.tokenize();

    assertEquals(2, tokens.size());
    assertEquals(TokenType.ACTION_BLOCK, tokens.get(0).type());
    assertEquals(" $$ = $1; ", tokens.get(0).value());
  }

  @Test
  void identifiers() throws LexerException {
    GrammarLexer lexer = new GrammarLexer("acload number _private test123");
    List<Token> tokens = lexer.tokenize();

    assertEquals(5, tokens.size());
    assertEquals(TokenType.IDENT, tokens.get(0).type());
    assertEquals("acload", tokens.get(0).value());
    assertEquals(TokenType.IDENT, tokens.get(1).type());
    assertEquals("number", tokens.get(1).value());
    assertEquals(TokenType.IDENT, tokens.get(2).type());
    assertEquals("_private", tokens.get(2).value());
    assertEquals(TokenType.IDENT, tokens.get(3).type());
    assertEquals("test123", tokens.get(3).value());
  }

  @Test
  void blockComment() throws LexerException {
    GrammarLexer lexer = new GrammarLexer("foo /* comment */ bar");
    List<Token> tokens = lexer.tokenize();

    assertEquals(3, tokens.size());
    assertEquals("foo", tokens.get(0).value());
    assertEquals("bar", tokens.get(1).value());
    assertEquals(TokenType.EOF, tokens.get(2).type());
  }

  @Test
  void whitespaceSkipped() throws LexerException {
    GrammarLexer lexer = new GrammarLexer("  foo  \n  bar  ");
    List<Token> tokens = lexer.tokenize();

    assertEquals(3, tokens.size());
    assertEquals("foo", tokens.get(0).value());
    assertEquals("bar", tokens.get(1).value());
  }

  @Test
  void lineColumnTracking() throws LexerException {
    GrammarLexer lexer = new GrammarLexer("foo\nbar");
    List<Token> tokens = lexer.tokenize();

    assertEquals(1, tokens.get(0).line());
    assertEquals(1, tokens.get(0).column());
    assertEquals(2, tokens.get(1).line());
    assertEquals(1, tokens.get(1).column());
  }

  @Test
  void unterminatedDoubleQuote() {
    GrammarLexer lexer = new GrammarLexer("\"unterminated");
    assertThrows(LexerException.class, lexer::tokenize);
  }

  @Test
  void unterminatedSingleQuote() {
    GrammarLexer lexer = new GrammarLexer("'unterminated");
    assertThrows(LexerException.class, lexer::tokenize);
  }

  @Test
  void unterminatedActionBlock() {
    GrammarLexer lexer = new GrammarLexer("< unterminated");
    assertThrows(LexerException.class, lexer::tokenize);
  }

  @Test
  void unterminatedBlockComment() {
    GrammarLexer lexer = new GrammarLexer("/* unterminated");
    assertThrows(LexerException.class, lexer::tokenize);
  }

  @Test
  void escapeSequencesInStrings() throws LexerException {
    GrammarLexer lexer = new GrammarLexer("\"hello\\\"world\"");
    List<Token> tokens = lexer.tokenize();

    assertEquals(TokenType.DOUBLE_QUOTE_STR, tokens.get(0).type());
    assertEquals("hello\\\"world", tokens.get(0).value());
  }

  @Test
  void multiLineActionBlock() throws LexerException {
    String source = "< foo\nbar\nbaz >";
    GrammarLexer lexer = new GrammarLexer(source);
    List<Token> tokens = lexer.tokenize();

    assertEquals(TokenType.ACTION_BLOCK, tokens.get(0).type());
    assertEquals(" foo\nbar\nbaz ", tokens.get(0).value());
  }
}
