package swe439.events;

import java.time.*;
import java.util.*;

public final class Section {
  private final String code;
  private final String name;
  private final int capacity;

  public Section(String code, String name, int capacity) {
    if (code == null || code.isBlank() || capacity < 1 || capacity > 100000)
      throw new IllegalArgumentException("Invalid section");
    this.code = code;
    this.name = Objects.requireNonNull(name);
    this.capacity = capacity;
  }

  public String getCode() {
    return code;
  }

  public String getName() {
    return name;
  }

  public int getCapacity() {
    return capacity;
  }
}
