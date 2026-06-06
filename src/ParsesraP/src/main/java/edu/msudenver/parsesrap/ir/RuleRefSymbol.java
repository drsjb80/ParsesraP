package edu.msudenver.parsesrap.ir;

public final class RuleRefSymbol extends Symbol {
  private final String ruleName;
  private Rule resolved;

  public RuleRefSymbol(String ruleName) {
    this.ruleName = ruleName;
    this.resolved = null;
  }

  public String getRuleName() {
    return ruleName;
  }

  public Rule getResolved() {
    return resolved;
  }

  public void setResolved(Rule rule) {
    this.resolved = rule;
  }

  @Override
  public <T> T accept(SymbolVisitor<T> visitor) {
    return visitor.visitRuleRef(this);
  }

  @Override
  public String toString() {
    return ruleName;
  }
}
