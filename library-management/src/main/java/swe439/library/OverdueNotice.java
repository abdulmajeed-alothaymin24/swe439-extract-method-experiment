package swe439.library;

import java.time.*;
import java.util.*;

public final class OverdueNotice {
  private final String destination;
  private final String title;
  private final LocalDate dueOn;

  public OverdueNotice(String destination, String title, LocalDate dueOn) {
    this.destination = destination;
    this.title = title;
    this.dueOn = dueOn;
  }

  public String getDestination() {
    return destination;
  }

  public String render() {
    return destination + ": " + title + " was due on " + dueOn;
  }
}
