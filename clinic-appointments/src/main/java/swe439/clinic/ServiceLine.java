package swe439.clinic;

import java.time.*;
import java.util.*;

public final class ServiceLine {
  private final String code;
  private final String description;
  private final long unitCents;
  private final int quantity;

  public ServiceLine(MedicalService service, int quantity) {
    if (quantity < 1 || quantity > 100) throw new IllegalArgumentException("Invalid quantity");
    this.code = service.getCode();
    this.description = service.getDescription();
    this.unitCents = service.getPriceCents();
    this.quantity = quantity;
  }

  public String getCode() {
    return code;
  }

  public long totalCents() {
    return Math.multiplyExact(unitCents, quantity);
  }

  public String render() {
    return description + " x" + quantity + " = " + totalCents();
  }
}
