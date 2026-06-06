package edu.msudenver.parsesrap.ir;

public final class RegexSymbol extends Symbol {
  private final String pattern;

  public RegexSymbol(String pattern) {
    this.pattern = pattern;
  }

  public String getPattern() {
    return pattern;
  }

  @Override
  public <T> T accept(SymbolVisitor<T> visitor) {
    return visitor.visitRegex(this);
  }

  @Override
  public String toString() {
    return "'" + pattern + "'";
  }
}
