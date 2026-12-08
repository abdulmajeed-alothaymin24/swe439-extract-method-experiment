package swe439.library;

import java.time.*;
import java.util.*;

public final class AcquisitionRequest {
  private final Book book;
  private final Supplier supplier;
  private final int quantity;
  private final long unitCostCents;
  private boolean approved;

  public AcquisitionRequest(Book book, Supplier supplier, int quantity, long unitCostCents) {
    if (quantity < 1 || quantity > 1000 || unitCostCents < 0)
      throw new IllegalArgumentException("Invalid acquisition");
    this.book = book;
    this.supplier = supplier;
    this.quantity = quantity;
    this.unitCostCents = unitCostCents;
  }

  public Book getBook() {
    return book;
  }

  public Supplier getSupplier() {
    return supplier;
  }

  public int getQuantity() {
    return quantity;
  }

  public long totalCents() {
    return Math.multiplyExact(quantity, unitCostCents);
  }

  public boolean isApproved() {
    return approved;
  }

  public void approve() {
    if (approved) throw new IllegalStateException("Already approved");
    approved = true;
  }
}
