package swe439.library;

import java.time.*;
import java.util.*;

public final class BookCopy {
  private final String barcode;
  private final Book book;
  private ShelfLocation location;
  private boolean onLoan;
  private boolean withdrawn;

  public BookCopy(String barcode, Book book, ShelfLocation location) {
    if (barcode == null || barcode.isBlank())
      throw new IllegalArgumentException("Barcode required");
    this.barcode = barcode;
    this.book = Objects.requireNonNull(book);
    this.location = Objects.requireNonNull(location);
  }

  public String getBarcode() {
    return barcode;
  }

  public Book getBook() {
    return book;
  }

  public ShelfLocation getLocation() {
    return location;
  }

  public boolean isAvailable() {
    return !onLoan && !withdrawn;
  }

  public boolean isWithdrawn() {
    return withdrawn;
  }

  public void checkOut() {
    if (!isAvailable()) throw new IllegalStateException("Copy unavailable");
    onLoan = true;
  }

  public void checkIn() {
    if (!onLoan) throw new IllegalStateException("Copy is not on loan");
    onLoan = false;
  }

  public void relocate(ShelfLocation value) {
    if (onLoan) throw new IllegalStateException("Cannot move loaned copy");
    location = Objects.requireNonNull(value);
  }

  public void withdraw() {
    if (onLoan) throw new IllegalStateException("Cannot withdraw loaned copy");
    withdrawn = true;
  }
}
