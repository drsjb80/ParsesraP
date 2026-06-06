package edu.msudenver.parsesrap.ir;

import java.util.List;

public final class GroupSymbol extends Symbol {
  public enum Kind {
    KLEENE_STAR,
    OPTIONAL
  }

  private final Kind kind;
  private final List<Symbol> body;

  public GroupSymbol(Kind kind, List<Symbol> body) {
    this.kind = kind;
    this.body = List.copyOf(body);
  }

  public Kind getKind() {
    return kind;
  }

  public List<Symbol> getBody() {
    return body;
  }

  @Override
  public <T> T accept(SymbolVisitor<T> visitor) {
    return visitor.visitGroup(this);
  }

  @Override
  public String toString() {
    String bodyStr = body.stream().map(Symbol::toString).reduce((a, b) -> a + " " + b).orElse("");
    return switch (kind) {
      case KLEENE_STAR -> "{ " + bodyStr + " }";
      case OPTIONAL -> "[ " + bodyStr + " ]";
    };
  }
}
