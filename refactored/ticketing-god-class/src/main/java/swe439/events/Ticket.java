package swe439.events;

import java.time.*;
import java.util.*;

public final class Ticket {
  private final String id;
  private final String orderId;
  private final String performanceId;
  private final String typeId;
  private final String attendeeId;
  private final long netBaseCents;
  private final long feeCents;
  private TicketStatus status = TicketStatus.ISSUED;

  public Ticket(
      String id,
      String orderId,
      String performanceId,
      String typeId,
      String attendeeId,
      long netBaseCents,
      long feeCents) {
    if (netBaseCents < 0 || feeCents < 0)
      throw new IllegalArgumentException("Negative ticket price");
    this.id = id;
    this.orderId = orderId;
    this.performanceId = performanceId;
    this.typeId = typeId;
    this.attendeeId = attendeeId;
    this.netBaseCents = netBaseCents;
    this.feeCents = feeCents;
  }

  public String getId() {
    return id;
  }

  public String getOrderId() {
    return orderId;
  }

  public String getPerformanceId() {
    return performanceId;
  }

  public String getTypeId() {
    return typeId;
  }

  public String getAttendeeId() {
    return attendeeId;
  }

  public long getNetBaseCents() {
    return netBaseCents;
  }

  public long paidCents() {
    return netBaseCents + feeCents;
  }

  public TicketStatus getStatus() {
    return status;
  }

  public void admit() {
    if (status != TicketStatus.ISSUED)
      throw new IllegalStateException("Ticket not valid for admission");
    status = TicketStatus.USED;
  }

  public void refund() {
    if (status != TicketStatus.ISSUED) throw new IllegalStateException("Ticket cannot be refunded");
    status = TicketStatus.REFUNDED;
  }
}
