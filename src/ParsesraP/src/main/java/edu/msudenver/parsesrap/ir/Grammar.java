package edu.msudenver.parsesrap.ir;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class Grammar {
  private final String sourceFile;
  private final List<Rule> rules;
  private final Map<String, Rule> byName;

  public Grammar(String sourceFile, List<Rule> rules) {
    this.sourceFile = sourceFile;
    this.rules = List.copyOf(rules);
    this.byName = rules.stream().collect(Collectors.toMap(Rule::getName, r -> r));
  }

  public String getSourceFile() {
    return sourceFile;
  }

  public List<Rule> getRules() {
    return rules;
  }

  public Rule getRule(String name) {
    return byName.get(name);
  }

  public boolean hasRule(String name) {
    return byName.containsKey(name);
  }
}
