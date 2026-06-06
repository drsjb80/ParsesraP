package edu.msudenver.parsesrap.ir;

import java.util.List;

public final class Alternative {
  private final int index;
  private final List<Symbol> symbols;
  private final ActionPair actions;

  public Alternative(int index, List<Symbol> symbols, ActionPair actions) {
    this.index = index;
    this.symbols = List.copyOf(symbols);
    this.actions = actions;
  }

  public int getIndex() {
    return index;
  }

  public List<Symbol> getSymbols() {
    return symbols;
  }

  public ActionPair getActions() {
    return actions;
  }
}
