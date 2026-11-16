package swe439.clinic;

import java.time.*;
import java.util.*;

public final class WeeklySchedule {
  private final Set<DayOfWeek> days;
  private final LocalTime opens;
  private final LocalTime closes;

  public WeeklySchedule(Set<DayOfWeek> days, LocalTime opens, LocalTime closes) {
    if (days.isEmpty() || !closes.isAfter(opens))
      throw new IllegalArgumentException("Invalid hours");
    this.days = Set.copyOf(days);
    this.opens = opens;
    this.closes = closes;
  }

  public boolean contains(TimeSlot slot) {
    return days.contains(slot.getStart().getDayOfWeek())
        && !slot.getStart().toLocalTime().isBefore(opens)
        && !slot.getEnd().toLocalTime().isAfter(closes);
  }

  public String describe() {
    return days + " " + opens + "-" + closes;
  }
}
