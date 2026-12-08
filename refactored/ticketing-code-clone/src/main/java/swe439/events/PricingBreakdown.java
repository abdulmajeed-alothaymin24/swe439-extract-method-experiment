package swe439.events;

import java.time.*;
import java.util.*;

public final class PricingBreakdown {
  private final long subtotal;
  private final long discount;
  private final long fees;

  public PricingBreakdown(long subtotal, long discount, long fees) {
    if (subtotal < 0 || discount < 0 || discount > subtotal || fees < 0)
      throw new IllegalArgumentException("Invalid pricing");
    this.subtotal = subtotal;
    this.discount = discount;
    this.fees = fees;
  }

  public long getSubtotal() {
    return subtotal;
  }

  public long getDiscount() {
    return discount;
  }

  public long getFees() {
    return fees;
  }

  public long totalCents() {
    return Math.addExact(subtotal - discount, fees);
  }

  public String render() {
    return "Subtotal="
        + subtotal
        + ", discount="
        + discount
        + ", fees="
        + fees
        + ", total="
        + totalCents()
        + " cents";
  }
}
