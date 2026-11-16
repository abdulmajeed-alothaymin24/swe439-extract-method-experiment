package swe439.events;

import java.time.*;
import java.util.*;

public final class PriceBand {
  private final long unitCents;
  private final long bookingFeeCents;
  private final LocalDateTime opens;
  private final LocalDateTime closes;

  public PriceBand(
      long unitCents, long bookingFeeCents, LocalDateTime opens, LocalDateTime closes) {
    if (unitCents < 0
        || unitCents > 100000000
        || bookingFeeCents < 0
        || bookingFeeCents > 1000000
        || !closes.isAfter(opens)) throw new IllegalArgumentException("Invalid price band");
    this.unitCents = unitCents;
    this.bookingFeeCents = bookingFeeCents;
    this.opens = opens;
    this.closes = closes;
  }

  public long getUnitCents() {
    return unitCents;
  }

  public long getBookingFeeCents() {
    return bookingFeeCents;
  }

  public boolean isOpenAt(LocalDateTime now) {
    return !now.isBefore(opens) && now.isBefore(closes);
  }
}
