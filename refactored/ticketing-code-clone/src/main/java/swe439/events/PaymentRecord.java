package swe439.events;

import java.time.*;
import java.util.*;

public final class PaymentRecord {
  private final String reference;
  private final String orderId;
  private final long cents;
  private final LocalDateTime paidAt;

  public PaymentRecord(String reference, String orderId, long cents, LocalDateTime paidAt) {
    if (reference == null || reference.isBlank() || cents < 0)
      throw new IllegalArgumentException("Invalid payment record");
    this.reference = reference;
    this.orderId = orderId;
    this.cents = cents;
    this.paidAt = paidAt;
  }

  public String getReference() {
    return reference;
  }

  public String getOrderId() {
    return orderId;
  }

  public long getCents() {
    return cents;
  }

  public String render() {
    return reference + ": " + cents + " cents at " + paidAt;
  }
}
