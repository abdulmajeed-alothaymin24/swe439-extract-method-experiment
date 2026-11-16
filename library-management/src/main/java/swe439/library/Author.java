package swe439.library;

import java.time.*;
import java.util.*;

public final class Author {
  private final String name;

  public Author(String name) {
    this.name = Objects.requireNonNull(name).strip();
    if (this.name.isEmpty()) throw new IllegalArgumentException("Author name required");
  }

  public String getName() {
    return name;
  }

  public boolean matches(String term) {
    return name.toLowerCase(Locale.ROOT).contains(term.toLowerCase(Locale.ROOT));
  }
}
