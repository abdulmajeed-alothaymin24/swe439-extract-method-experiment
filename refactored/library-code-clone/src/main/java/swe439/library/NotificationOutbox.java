package swe439.library;

import java.time.*;
import java.util.*;

public final class NotificationOutbox {
  private final Map<String, OverdueNotice> notices = new LinkedHashMap<>();

  public boolean enqueue(String key, OverdueNotice notice) {
    return notices.putIfAbsent(key, notice) == null;
  }

  public List<OverdueNotice> pending() {
    return List.copyOf(notices.values());
  }

  public List<OverdueNotice> forEmail(String email) {
    return notices.values().stream().filter(n -> n.getDestination().equals(email)).toList();
  }
}
