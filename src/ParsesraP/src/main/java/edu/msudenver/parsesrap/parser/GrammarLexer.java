package edu.msudenver.parsesrap.parser;

import java.util.ArrayList;
import java.util.List;

public final class GrammarLexer {
  private final String source;
  private int pos;
  private int line;
  private int column;

  public GrammarLexer(String source) {
    this.source = source;
    this.pos = 0;
    this.line = 1;
    this.column = 1;
  }

  public List<Token> tokenize() throws LexerException {
    List<Token> tokens = new ArrayList<>();

    while (pos < source.length()) {
      skipWhitespaceAndComments();

      if (pos >= source.length()) {
        break;
      }

      char ch = source.charAt(pos);

      switch (ch) {
        case '(' -> {
          tokens.add(new Token(TokenType.LPAREN, "(", line, column));
          advance();
        }
        case ')' -> {
          tokens.add(new Token(TokenType.RPAREN, ")", line, column));
          advance();
        }
        case '{' -> {
          tokens.add(new Token(TokenType.LBRACE, "{", line, column));
          advance();
        }
        case '}' -> {
          tokens.add(new Token(TokenType.RBRACE, "}", line, column));
          advance();
        }
        case '[' -> {
          tokens.add(new Token(TokenType.LBRACKET, "[", line, column));
          advance();
        }
        case ']' -> {
          tokens.add(new Token(TokenType.RBRACKET, "]", line, column));
          advance();
        }
        case ':' -> {
          tokens.add(new Token(TokenType.COLON, ":", line, column));
          advance();
        }
        case '|' -> {
          tokens.add(new Token(TokenType.PIPE, "|", line, column));
          advance();
        }
        case '"' -> tokens.add(scanDoubleQuotedString());
        case '\'' -> tokens.add(scanSingleQuotedString());
        case '<' -> tokens.add(scanActionBlock());
        case '*' -> {
          tokens.add(new Token(TokenType.STAR, "*", line, column));
          advance();
        }
        default -> {
          if (Character.isLetter(ch) || ch == '_') {
            tokens.add(scanIdent());
          } else {
            throw new LexerException("Unexpected character: " + ch, line, column);
          }
        }
      }
    }

    tokens.add(new Token(TokenType.EOF, "", line, column));
    return tokens;
  }

  private void skipWhitespaceAndComments() throws LexerException {
    while (pos < source.length()) {
      char ch = source.charAt(pos);

      if (Character.isWhitespace(ch)) {
        if (ch == '\n') {
          line++;
          column = 1;
        } else {
          column++;
        }
        pos++;
      } else if (ch == '/' && pos + 1 < source.length() && source.charAt(pos + 1) == '*') {
        skipBlockComment();
      } else {
        break;
      }
    }
  }

  private void skipBlockComment() throws LexerException {
    pos += 2;
    column += 2;

    while (pos < source.length()) {
      if (source.charAt(pos) == '*' && pos + 1 < source.length() && source.charAt(pos + 1) == '/') {
        pos += 2;
        column += 2;
        return;
      }

      if (source.charAt(pos) == '\n') {
        line++;
        column = 1;
      } else {
        column++;
      }
      pos++;
    }

    throw new LexerException("Unterminated block comment", line, column);
  }

  private Token scanDoubleQuotedString() throws LexerException {
    int startLine = line;
    int startCol = column;
    advance();

    StringBuilder sb = new StringBuilder();

    while (pos < source.length() && source.charAt(pos) != '"') {
      if (source.charAt(pos) == '\\' && pos + 1 < source.length()) {
        sb.append(source.charAt(pos));
        advance();
        sb.append(source.charAt(pos));
        advance();
      } else {
        if (source.charAt(pos) == '\n') {
          line++;
          column = 1;
        } else {
          column++;
        }
        sb.append(source.charAt(pos));
        pos++;
      }
    }

    if (pos >= source.length()) {
      throw new LexerException("Unterminated double-quoted string", startLine, startCol);
    }

    advance();
    return new Token(TokenType.DOUBLE_QUOTE_STR, sb.toString(), startLine, startCol);
  }

  private Token scanSingleQuotedString() throws LexerException {
    int startLine = line;
    int startCol = column;
    advance();

    StringBuilder sb = new StringBuilder();

    while (pos < source.length() && source.charAt(pos) != '\'') {
      if (source.charAt(pos) == '\\' && pos + 1 < source.length()) {
        sb.append(source.charAt(pos));
        advance();
        sb.append(source.charAt(pos));
        advance();
      } else {
        if (source.charAt(pos) == '\n') {
          line++;
          column = 1;
        } else {
          column++;
        }
        sb.append(source.charAt(pos));
        pos++;
      }
    }

    if (pos >= source.length()) {
      throw new LexerException("Unterminated single-quoted string", startLine, startCol);
    }

    advance();
    return new Token(TokenType.SINGLE_QUOTE_STR, sb.toString(), startLine, startCol);
  }

  private Token scanActionBlock() throws LexerException {
    int startLine = line;
    int startCol = column;
    advance();

    if (pos < source.length() && source.charAt(pos) == '>') {
      advance();
      return new Token(TokenType.ACTION_BLOCK, "", startLine, startCol);
    }

    StringBuilder sb = new StringBuilder();

    while (pos < source.length() && source.charAt(pos) != '>') {
      if (source.charAt(pos) == '\n') {
        line++;
        column = 1;
      } else {
        column++;
      }
      sb.append(source.charAt(pos));
      pos++;
    }

    if (pos >= source.length()) {
      throw new LexerException("Unterminated action block", startLine, startCol);
    }

    advance();
    return new Token(TokenType.ACTION_BLOCK, sb.toString(), startLine, startCol);
  }

  private Token scanIdent() {
    int startLine = line;
    int startCol = column;
    StringBuilder sb = new StringBuilder();

    while (pos < source.length() && (Character.isLetterOrDigit(source.charAt(pos)) || source.charAt(pos) == '_')) {
      sb.append(source.charAt(pos));
      column++;
      pos++;
    }

    return new Token(TokenType.IDENT, sb.toString(), startLine, startCol);
  }

  private void advance() {
    if (pos < source.length()) {
      if (source.charAt(pos) == '\n') {
        line++;
        column = 1;
      } else {
        column++;
      }
      pos++;
    }
  }
}
