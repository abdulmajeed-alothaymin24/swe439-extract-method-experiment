package swe439.events;

import java.time.*;
import java.util.*;

public final class Performance {
  private final String id;
  private final Event event;
  private final Venue venue;
  private final LocalDateTime startsAt;

  public Performance(String id, Event event, Venue venue, LocalDateTime startsAt) {
    if (id == null || id.isBlank()) throw new IllegalArgumentException("Performance ID required");
    this.id = id;
    this.event = Objects.requireNonNull(event);
    this.venue = Objects.requireNonNull(venue);
    this.startsAt = Objects.requireNonNull(startsAt);
  }

  public String getId() {
    return id;
  }

  public Event getEvent() {
    return event;
  }

  public Venue getVenue() {
    return venue;
  }

  public LocalDateTime getStartsAt() {
    return startsAt;
  }

  public boolean canSellAt(LocalDateTime time) {
    return !event.isCancelled() && time.isBefore(startsAt);
  }
}
