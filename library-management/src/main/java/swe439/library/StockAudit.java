package swe439.library;

import java.time.*;
import java.util.*;

public final class StockAudit {
  private final Set<String> expected;
  private final Set<String> scanned;

  public StockAudit(Set<String> expected, Set<String> scanned) {
    this.expected = Set.copyOf(expected);
    this.scanned = Set.copyOf(scanned);
  }

  public Set<String> missing() {
    Set<String> result = new TreeSet<>(expected);
    result.removeAll(scanned);
    return Set.copyOf(result);
  }

  public Set<String> unexpected() {
    Set<String> result = new TreeSet<>(scanned);
    result.removeAll(expected);
    return Set.copyOf(result);
  }

  public boolean reconciled() {
    return missing().isEmpty() && unexpected().isEmpty();
  }
}
