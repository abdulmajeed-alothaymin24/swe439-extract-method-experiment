package swe439.events;

import java.time.*;
import java.util.*;

public final class Reservation {
  private final String id;
  private final String attendeeId;
  private final String performanceId;
  private final List<ReservationItem> items;
  private final LocalDateTime expiresAt;
  private ReservationStatus status = ReservationStatus.HELD;

  public Reservation(
      String id,
      String attendeeId,
      String performanceId,
      List<ReservationItem> items,
      LocalDateTime expiresAt) {
    this.id = id;
    this.attendeeId = attendeeId;
    this.performanceId = performanceId;
    this.items = List.copyOf(items);
    this.expiresAt = expiresAt;
  }

  public String getId() {
    return id;
  }

  public String getAttendeeId() {
    return attendeeId;
  }

  public String getPerformanceId() {
    return performanceId;
  }

  public List<ReservationItem> getItems() {
    return items;
  }

  public LocalDateTime getExpiresAt() {
    return expiresAt;
  }

  public ReservationStatus getStatus() {
    return status;
  }

  public boolean isExpiredAt(LocalDateTime now) {
    return !now.isBefore(expiresAt);
  }

  public void finish(ReservationStatus next) {
    if (status != ReservationStatus.HELD || next == ReservationStatus.HELD)
      throw new IllegalStateException("Invalid reservation transition");
    status = Objects.requireNonNull(next);
  }
}
