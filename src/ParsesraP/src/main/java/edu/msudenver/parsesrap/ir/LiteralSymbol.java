package edu.msudenver.parsesrap.ir;

public final class LiteralSymbol extends Symbol {
  private final String text;

  public LiteralSymbol(String text) {
    this.text = text;
  }

  public String getText() {
    return text;
  }

  @Override
  public <T> T accept(SymbolVisitor<T> visitor) {
    return visitor.visitLiteral(this);
  }

  @Override
  public String toString() {
    return "\"" + text + "\"";
  }
}
