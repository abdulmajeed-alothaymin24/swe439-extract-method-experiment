package swe439.events;

import java.time.*;
import java.util.*;

public final class ReservationItem {
  private final String typeId;
  private final int quantity;

  public ReservationItem(String typeId, int quantity) {
    if (typeId == null || typeId.isBlank() || quantity < 1 || quantity > 100)
      throw new IllegalArgumentException("Invalid reservation item");
    this.typeId = typeId;
    this.quantity = quantity;
  }

  public String getTypeId() {
    return typeId;
  }

  public int getQuantity() {
    return quantity;
  }
}
