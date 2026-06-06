package edu.msudenver.parsesrap.ir;

import java.util.List;

public final class Rule {
  private final String name;
  private final String returnType;
  private final List<Alternative> alternatives;

  public Rule(String name, String returnType, List<Alternative> alternatives) {
    this.name = name;
    this.returnType = returnType;
    this.alternatives = List.copyOf(alternatives);
  }

  public String getName() {
    return name;
  }

  public String getReturnType() {
    return returnType;
  }

  public List<Alternative> getAlternatives() {
    return alternatives;
  }

  public boolean hasReturnType() {
    return returnType != null && !returnType.isEmpty();
  }
}
