package swe439.events;

import java.time.*;
import java.util.*;

public final class RefundPolicy {
  private final int fullRefundHours;
  private final int partialRefundHours;

  public RefundPolicy(int fullRefundHours, int partialRefundHours) {
    if (partialRefundHours < 0 || fullRefundHours <= partialRefundHours)
      throw new IllegalArgumentException("Invalid refund windows");
    this.fullRefundHours = fullRefundHours;
    this.partialRefundHours = partialRefundHours;
  }

  public long amount(Ticket ticket, Performance performance, LocalDateTime now) {
    if (ticket.getStatus() != TicketStatus.ISSUED)
      throw new IllegalStateException("Ticket used or already refunded");
    if (performance.getEvent().isCancelled()) return ticket.paidCents();
    if (!now.isAfter(performance.getStartsAt().minusHours(fullRefundHours)))
      return ticket.getNetBaseCents();
    if (!now.isAfter(performance.getStartsAt().minusHours(partialRefundHours)))
      return ticket.getNetBaseCents() / 2;
    throw new IllegalStateException("Refund window closed");
  }
}
