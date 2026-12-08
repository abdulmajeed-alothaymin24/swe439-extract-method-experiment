package swe439.clinic;

import java.time.*;
import java.util.*;

public final class Receipt {
  private final String invoiceId;
  private final long cents;
  private final LocalDate date;

  public Receipt(String invoiceId, long cents, LocalDate date) {
    if (cents <= 0) throw new IllegalArgumentException("Positive receipt required");
    this.invoiceId = invoiceId;
    this.cents = cents;
    this.date = Objects.requireNonNull(date);
  }

  public String getInvoiceId() {
    return invoiceId;
  }

  public long getCents() {
    return cents;
  }

  public String render() {
    return invoiceId + ": received " + cents + " cents on " + date;
  }
}
