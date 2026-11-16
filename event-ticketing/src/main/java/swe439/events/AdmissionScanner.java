package swe439.events;

import java.time.*;
import java.util.*;

public final class AdmissionScanner {
  private int admissions;

  public void scan(Ticket ticket, Performance performance, LocalDateTime now) {
    if (!ticket.getPerformanceId().equals(performance.getId()))
      throw new IllegalArgumentException("Wrong performance");
    if (performance.getEvent().isCancelled()) throw new IllegalStateException("Event cancelled");
    if (now.isBefore(performance.getStartsAt().minusHours(2))
        || now.isAfter(performance.getStartsAt().plusHours(4)))
      throw new IllegalStateException("Outside admission window");
    ticket.admit();
    admissions++;
  }

  public int getAdmissions() {
    return admissions;
  }
}
