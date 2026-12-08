package swe439.events;

import java.time.*;
import java.util.*;

public final class Refund {
  private final String ticketId;
  private final long cents;
  private final LocalDateTime at;
  private final String reason;

  public Refund(String ticketId, long cents, LocalDateTime at, String reason) {
    if (cents < 0 || reason == null || reason.isBlank())
      throw new IllegalArgumentException("Invalid refund");
    this.ticketId = ticketId;
    this.cents = cents;
    this.at = Objects.requireNonNull(at);
    this.reason = reason;
  }

  public String getTicketId() {
    return ticketId;
  }

  public long getCents() {
    return cents;
  }

  public String render() {
    return ticketId + ": refunded " + cents + " cents at " + at + " (" + reason + ")";
  }
}
