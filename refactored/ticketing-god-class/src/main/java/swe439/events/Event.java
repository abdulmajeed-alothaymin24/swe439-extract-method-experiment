package swe439.events;

import java.time.*;
import java.util.*;

public final class Event {
  private final String id;
  private final String title;
  private final String organizer;
  private boolean cancelled;

  public Event(String id, String title, String organizer) {
    if (id == null || id.isBlank() || title == null || title.isBlank())
      throw new IllegalArgumentException("Event identity required");
    this.id = id;
    this.title = title;
    this.organizer = Objects.requireNonNull(organizer);
  }

  public String getId() {
    return id;
  }

  public String getTitle() {
    return title;
  }

  public String getOrganizer() {
    return organizer;
  }

  public boolean isCancelled() {
    return cancelled;
  }

  public void cancel() {
    if (cancelled) throw new IllegalStateException("Already cancelled");
    cancelled = true;
  }
}
