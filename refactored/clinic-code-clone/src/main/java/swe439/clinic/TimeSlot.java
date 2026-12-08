package swe439.clinic;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

public final class TimeSlot {
  private final LocalDateTime start;
  private final LocalDateTime end;

  public TimeSlot(LocalDateTime start, LocalDateTime end) {
    if (start == null
        || end == null
        || !end.isAfter(start)
        || !start.toLocalDate().equals(end.toLocalDate()))
      throw new IllegalArgumentException("Visit must end after start on same day");
    this.start = start;
    this.end = end;
  }

  public LocalDateTime getStart() {
    return start;
  }

  public LocalDateTime getEnd() {
    return end;
  }

  public long minutes() {
    return ChronoUnit.MINUTES.between(start, end);
  }

  public boolean overlaps(TimeSlot other) {
    return start.isBefore(other.end) && other.start.isBefore(end);
  }
}
