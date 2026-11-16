package swe439.events;

import java.time.*;
import java.util.*;

public final class SalesReport {
  private final int orders;
  private final int activeTickets;
  private final int refundedTickets;
  private final long netCents;

  public SalesReport(int orders, int activeTickets, int refundedTickets, long netCents) {
    this.orders = orders;
    this.activeTickets = activeTickets;
    this.refundedTickets = refundedTickets;
    this.netCents = netCents;
  }

  public int getActiveTickets() {
    return activeTickets;
  }

  public int getRefundedTickets() {
    return refundedTickets;
  }

  public long getNetCents() {
    return netCents;
  }

  public String render() {
    return "Orders="
        + orders
        + ", active tickets="
        + activeTickets
        + ", refunded="
        + refundedTickets
        + ", net="
        + netCents
        + " cents";
  }
}
