package swe439.library;

import java.time.*;
import java.util.*;

public final class Supplier {
  private final String name;
  private final Set<String> categories;

  public Supplier(String name, Set<String> categories) {
    this.name = Objects.requireNonNull(name);
    this.categories = Set.copyOf(categories);
  }

  public String getName() {
    return name;
  }

  public boolean supplies(String category) {
    return categories.contains(category);
  }
}
