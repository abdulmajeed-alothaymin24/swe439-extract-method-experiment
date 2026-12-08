package swe439.library;

import java.time.*;
import java.util.*;

public final class Reservation {
  private final String id;
  private final String isbn;
  private final String memberId;
  private final LocalDate requestedOn;
  private boolean active = true;

  public Reservation(String id, String isbn, String memberId, LocalDate requestedOn) {
    this.id = id;
    this.isbn = isbn;
    this.memberId = memberId;
    this.requestedOn = requestedOn;
  }

  public String getId() {
    return id;
  }

  public String getIsbn() {
    return isbn;
  }

  public String getMemberId() {
    return memberId;
  }

  public LocalDate getRequestedOn() {
    return requestedOn;
  }

  public boolean isActive() {
    return active;
  }

  public void complete() {
    if (!active) throw new IllegalStateException("Reservation already closed");
    active = false;
  }
}
