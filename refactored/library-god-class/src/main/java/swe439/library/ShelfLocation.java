package swe439.library;

import java.time.*;
import java.util.*;

public final class ShelfLocation {
  private final String aisle;
  private final int shelf;

  public ShelfLocation(String aisle, int shelf) {
    if (aisle == null || aisle.isBlank() || shelf < 1)
      throw new IllegalArgumentException("Invalid shelf");
    this.aisle = aisle;
    this.shelf = shelf;
  }

  public String label() {
    return aisle + "-" + shelf;
  }

  public boolean isInAisle(String value) {
    return aisle.equals(value);
  }
}
