package edu.msudenver.parsesrap.ir;

public sealed abstract class Symbol permits LiteralSymbol, RegexSymbol, RuleRefSymbol, GroupSymbol {
  public abstract <T> T accept(SymbolVisitor<T> visitor);

  public interface SymbolVisitor<T> {
    T visitLiteral(LiteralSymbol sym);

    T visitRegex(RegexSymbol sym);

    T visitRuleRef(RuleRefSymbol sym);

    T visitGroup(GroupSymbol sym);
  }
}
