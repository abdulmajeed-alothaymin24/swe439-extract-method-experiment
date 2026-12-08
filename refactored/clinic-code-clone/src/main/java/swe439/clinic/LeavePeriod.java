package swe439.clinic;

import java.time.*;
import java.util.*;

public final class LeavePeriod {
  private final LocalDate first;
  private final LocalDate last;
  private final String reason;

  public LeavePeriod(LocalDate first, LocalDate last, String reason) {
    if (last.isBefore(first)) throw new IllegalArgumentException("Invalid leave");
    this.first = first;
    this.last = last;
    this.reason = Objects.requireNonNull(reason);
  }

  public boolean includes(LocalDate day) {
    return !day.isBefore(first) && !day.isAfter(last);
  }

  public String getReason() {
    return reason;
  }
}
