package swe439.library;

import java.time.*;
import java.util.*;

public final class Payment {
  private final String memberId;
  private final long cents;
  private final LocalDate date;

  public Payment(String memberId, long cents, LocalDate date) {
    if (cents <= 0) throw new IllegalArgumentException("Positive payment required");
    this.memberId = memberId;
    this.cents = cents;
    this.date = Objects.requireNonNull(date);
  }

  public String getMemberId() {
    return memberId;
  }

  public long getCents() {
    return cents;
  }

  public String receipt() {
    return memberId + ": paid " + cents + " cents on " + date;
  }
}
