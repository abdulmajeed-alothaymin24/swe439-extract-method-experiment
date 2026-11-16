package swe439.clinic;

import java.time.*;
import java.util.*;

public final class Room {
  private final String number;
  private final Set<Specialty> capabilities;

  public Room(String number, Set<Specialty> capabilities) {
    if (number == null || number.isBlank() || capabilities.isEmpty())
      throw new IllegalArgumentException("Invalid room");
    this.number = number;
    this.capabilities = Set.copyOf(capabilities);
  }

  public String getNumber() {
    return number;
  }

  public boolean supports(Specialty specialty) {
    return capabilities.contains(specialty);
  }
}
