package edu.msudenver.parsesrap.ir;

public record ActionPair(String inputAction, String outputAction) {
  public static final ActionPair EMPTY = new ActionPair("", "");

  public boolean isInputEmpty() {
    return inputAction.isEmpty();
  }

  public boolean isOutputEmpty() {
    return outputAction.isEmpty();
  }
}
