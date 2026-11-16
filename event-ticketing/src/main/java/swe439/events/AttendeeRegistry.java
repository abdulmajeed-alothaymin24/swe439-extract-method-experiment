package swe439.events;

import java.time.*;
import java.util.*;

public final class AttendeeRegistry {
  private final Map<String, Attendee> attendees = new LinkedHashMap<>();

  public void add(Attendee attendee) {
    if (attendees.putIfAbsent(attendee.getId(), attendee) != null)
      throw new IllegalArgumentException("Duplicate attendee");
  }

  public Attendee require(String id) {
    Attendee a = attendees.get(id);
    if (a == null) throw new IllegalArgumentException("Unknown attendee");
    return a;
  }

  public List<Attendee> all() {
    return List.copyOf(attendees.values());
  }
}
