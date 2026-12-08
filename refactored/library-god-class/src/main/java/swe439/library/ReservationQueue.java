package swe439.library;

import java.time.*;
import java.util.*;

public final class ReservationQueue {
  private final List<Reservation> requests = new ArrayList<>();

  public Reservation add(String isbn, String memberId, LocalDate date) {
    if (requests.stream()
        .anyMatch(
            r -> r.isActive() && r.getIsbn().equals(isbn) && r.getMemberId().equals(memberId)))
      throw new IllegalStateException("Duplicate reservation");
    Reservation r = new Reservation("R" + (requests.size() + 1), isbn, memberId, date);
    requests.add(r);
    return r;
  }

  public Reservation require(String id) {
    return requests.stream()
        .filter(r -> r.getId().equals(id))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unknown reservation"));
  }

  public Optional<Reservation> first(String isbn) {
    return requests.stream().filter(r -> r.isActive() && r.getIsbn().equals(isbn)).findFirst();
  }

  public List<Reservation> active() {
    return requests.stream().filter(Reservation::isActive).toList();
  }
}
