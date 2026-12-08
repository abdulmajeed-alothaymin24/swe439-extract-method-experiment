package swe439.events;

import java.time.*;
import java.util.*;

public final class Order {
  private final String id;
  private final String reservationId;
  private final String attendeeId;
  private final List<OrderLine> lines;
  private final List<String> ticketIds;
  private final PricingBreakdown pricing;

  public Order(
      String id,
      String reservationId,
      String attendeeId,
      List<OrderLine> lines,
      List<String> ticketIds,
      PricingBreakdown pricing) {
    this.id = id;
    this.reservationId = reservationId;
    this.attendeeId = attendeeId;
    this.lines = List.copyOf(lines);
    this.ticketIds = List.copyOf(ticketIds);
    this.pricing = pricing;
  }

  public String getId() {
    return id;
  }

  public String getReservationId() {
    return reservationId;
  }

  public String getAttendeeId() {
    return attendeeId;
  }

  public List<OrderLine> getLines() {
    return lines;
  }

  public List<String> getTicketIds() {
    return ticketIds;
  }

  public PricingBreakdown getPricing() {
    return pricing;
  }

  public String render() {
    return "Order " + id + ": " + ticketIds.size() + " tickets; " + pricing.render();
  }
}
