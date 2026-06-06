package edu.msudenver.parsesrap.parser;

public final class ParseException extends Exception {
  private final Token token;

  public ParseException(String message, Token token) {
    super(String.format("%s at %s", message, token));
    this.token = token;
  }

  public Token getToken() {
    return token;
  }
}
