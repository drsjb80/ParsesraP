package edu.msudenver.parsesrap.parser;

public record Token(TokenType type, String value, int line, int column) {
  @Override
  public String toString() {
    return String.format("Token(%s, %s, %d:%d)", type, value, line, column);
  }
}
