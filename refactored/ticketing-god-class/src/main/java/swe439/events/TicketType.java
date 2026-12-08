package swe439.events;

import java.time.*;
import java.util.*;

public final class TicketType {
  private final String id;
  private final String label;
  private final Section section;
  private final int minimumAge;
  private final int orderLimit;

  public TicketType(String id, String label, Section section, int minimumAge, int orderLimit) {
    if (id == null || id.isBlank() || minimumAge < 0 || orderLimit < 1 || orderLimit > 100)
      throw new IllegalArgumentException("Invalid ticket type");
    this.id = id;
    this.label = Objects.requireNonNull(label);
    this.section = Objects.requireNonNull(section);
    this.minimumAge = minimumAge;
    this.orderLimit = orderLimit;
  }

  public String getId() {
    return id;
  }

  public String getLabel() {
    return label;
  }

  public Section getSection() {
    return section;
  }

  public int getMinimumAge() {
    return minimumAge;
  }

  public int getOrderLimit() {
    return orderLimit;
  }
}
