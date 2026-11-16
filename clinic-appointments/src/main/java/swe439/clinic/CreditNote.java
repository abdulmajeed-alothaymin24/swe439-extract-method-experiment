package swe439.clinic;

import java.time.*;
import java.util.*;

public final class CreditNote {
  private final String invoiceId;
  private final long cents;
  private final String reason;

  public CreditNote(String invoiceId, long cents, String reason) {
    if (cents <= 0 || reason == null || reason.isBlank())
      throw new IllegalArgumentException("Positive refund and reason required");
    this.invoiceId = invoiceId;
    this.cents = cents;
    this.reason = reason;
  }

  public String getInvoiceId() {
    return invoiceId;
  }

  public long getCents() {
    return cents;
  }

  public String render() {
    return "Refund " + cents + " cents: " + reason;
  }
}
