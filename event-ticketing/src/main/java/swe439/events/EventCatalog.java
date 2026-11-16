package swe439.events;

import java.time.*;
import java.util.*;

public final class EventCatalog {
  private final Map<String, Event> events = new LinkedHashMap<>();
  private final Map<String, Performance> performances = new LinkedHashMap<>();
  private final Map<String, Map<String, TicketType>> types = new LinkedHashMap<>();
  private final Map<String, Map<String, PriceBand>> prices = new LinkedHashMap<>();

  public void addEvent(Event event) {
    if (events.putIfAbsent(event.getId(), event) != null)
      throw new IllegalArgumentException("Duplicate event");
  }

  public Event event(String id) {
    Event e = events.get(id);
    if (e == null) throw new IllegalArgumentException("Unknown event");
    return e;
  }

  public void schedule(Performance performance) {
    if (event(performance.getEvent().getId()) != performance.getEvent())
      throw new IllegalArgumentException("Unregistered event instance");
    if (performances.putIfAbsent(performance.getId(), performance) != null)
      throw new IllegalArgumentException("Duplicate performance");
    types.put(performance.getId(), new LinkedHashMap<>());
    prices.put(performance.getId(), new LinkedHashMap<>());
  }

  public Performance performance(String id) {
    Performance p = performances.get(id);
    if (p == null) throw new IllegalArgumentException("Unknown performance");
    return p;
  }

  public List<Performance> performances() {
    return List.copyOf(performances.values());
  }

  public List<TicketType> types(String performanceId) {
    performance(performanceId);
    return List.copyOf(types.get(performanceId).values());
  }

  public void addType(String performanceId, TicketType type) {
    performance(performanceId);
    if (types.get(performanceId).values().stream()
        .anyMatch(t -> t.getSection().getCode().equals(type.getSection().getCode())))
      throw new IllegalArgumentException("One ticket type per section");
    if (types.get(performanceId).putIfAbsent(type.getId(), type) != null)
      throw new IllegalArgumentException("Duplicate ticket type");
  }

  public TicketType type(String performanceId, String typeId) {
    performance(performanceId);
    TicketType t = types.get(performanceId).get(typeId);
    if (t == null) throw new IllegalArgumentException("Unknown ticket type");
    return t;
  }

  public void price(String performanceId, String typeId, PriceBand band) {
    type(performanceId, typeId);
    prices.get(performanceId).put(typeId, Objects.requireNonNull(band));
  }

  public PriceBand price(String performanceId, String typeId) {
    type(performanceId, typeId);
    PriceBand p = prices.get(performanceId).get(typeId);
    if (p == null) throw new IllegalStateException("Price not configured");
    return p;
  }
}
