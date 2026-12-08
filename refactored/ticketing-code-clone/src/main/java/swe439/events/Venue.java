package swe439.events;

import java.time.*;
import java.util.*;

public final class Venue {
  private final String name;
  private final String city;
  private final int legalCapacity;

  public Venue(String name, String city, int legalCapacity) {
    if (name == null || name.isBlank() || legalCapacity < 1 || legalCapacity > 100000)
      throw new IllegalArgumentException("Invalid venue");
    this.name = name;
    this.city = Objects.requireNonNull(city);
    this.legalCapacity = legalCapacity;
  }

  public String getName() {
    return name;
  }

  public String getCity() {
    return city;
  }

  public int getLegalCapacity() {
    return legalCapacity;
  }

  public String display() {
    return name + ", " + city;
  }
}
