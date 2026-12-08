package swe439.library;

import java.time.*;
import java.util.*;

public final class Publisher {
  private final String name;
  private final String country;

  public Publisher(String name, String country) {
    this.name = Objects.requireNonNull(name);
    this.country = Objects.requireNonNull(country);
  }

  public String getName() {
    return name;
  }

  public String getCountry() {
    return country;
  }

  public String citation() {
    return name + ", " + country;
  }
}
