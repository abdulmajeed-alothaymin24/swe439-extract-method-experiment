package swe439.clinic;

import java.time.*;
import java.util.*;

public final class Reminder {
  private final String appointmentId;
  private final String email;
  private final LocalDateTime start;

  public Reminder(String appointmentId, String email, LocalDateTime start) {
    this.appointmentId = appointmentId;
    this.email = email;
    this.start = start;
  }

  public String getAppointmentId() {
    return appointmentId;
  }

  public String render() {
    return email + ": appointment " + appointmentId + " at " + start;
  }
}
