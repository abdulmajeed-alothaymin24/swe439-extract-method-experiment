package swe439.events;

import java.time.*;
import java.util.*;

public final class Basket {
  private final Map<String, Integer> quantities = new LinkedHashMap<>();

  public Basket add(String typeId, int quantity) {
    new ReservationItem(typeId, quantity);
    int total = quantities.values().stream().mapToInt(Integer::intValue).sum();
    if (total + quantity > 100) throw new IllegalArgumentException("Basket maximum is 100 tickets");
    quantities.merge(typeId, quantity, Integer::sum);
    return this;
  }

  public List<ReservationItem> items() {
    if (quantities.isEmpty()) throw new IllegalStateException("Empty basket");
    return quantities.entrySet().stream()
        .map(e -> new ReservationItem(e.getKey(), e.getValue()))
        .toList();
  }

  public int size() {
    return quantities.values().stream().mapToInt(Integer::intValue).sum();
  }
}
