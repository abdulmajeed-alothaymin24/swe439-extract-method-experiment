package swe439.events;

import java.time.*;
import java.util.*;

public final class OrderLine {
  private final String typeId;
  private final int quantity;
  private final long unitCents;
  private final long feeCents;

  public OrderLine(String typeId, int quantity, PriceBand band) {
    this.typeId = typeId;
    this.quantity = quantity;
    this.unitCents = band.getUnitCents();
    this.feeCents = band.getBookingFeeCents();
  }

  public String getTypeId() {
    return typeId;
  }

  public int getQuantity() {
    return quantity;
  }

  public long getUnitCents() {
    return unitCents;
  }

  public long getFeeCents() {
    return feeCents;
  }

  public long grossCents() {
    return Math.multiplyExact(unitCents + feeCents, quantity);
  }
}
