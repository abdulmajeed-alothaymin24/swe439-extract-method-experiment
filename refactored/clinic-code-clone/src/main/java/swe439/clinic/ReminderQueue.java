package swe439.clinic;

import java.time.*;
import java.util.*;

public final class ReminderQueue {
  private final Map<String, Reminder> pending = new LinkedHashMap<>();

  public boolean add(String key, Reminder reminder) {
    return pending.putIfAbsent(key, reminder) == null;
  }

  public List<Reminder> all() {
    return List.copyOf(pending.values());
  }

  public void removeAppointment(String id) {
    pending.values().removeIf(r -> r.getAppointmentId().equals(id));
  }
}
