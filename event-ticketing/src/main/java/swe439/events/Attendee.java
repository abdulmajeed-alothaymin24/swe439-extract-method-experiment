package swe439.events;

import java.time.*;
import java.util.*;

public final class Attendee {
  private final String id;
  private final String name;
  private final LocalDate birthDate;
  private String email;
  private boolean blocked;

  public Attendee(String id, String name, LocalDate birthDate, String email) {
    if (id == null || id.isBlank() || name == null || name.isBlank())
      throw new IllegalArgumentException("Attendee identity required");
    this.id = id;
    this.name = name;
    this.birthDate = Objects.requireNonNull(birthDate);
    updateEmail(email);
  }

  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getEmail() {
    return email;
  }

  public boolean isBlocked() {
    return blocked;
  }

  public int ageOn(LocalDate day) {
    if (day.isBefore(birthDate)) throw new IllegalArgumentException("Event before birth date");
    return Period.between(birthDate, day).getYears();
  }

  public void updateEmail(String value) {
    if (value == null || !value.contains("@")) throw new IllegalArgumentException("Invalid email");
    email = value;
  }

  public void block() {
    blocked = true;
  }

  public void unblock() {
    blocked = false;
  }
}
