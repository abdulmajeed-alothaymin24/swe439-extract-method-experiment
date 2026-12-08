package swe439.clinic;

import java.time.*;
import java.util.*;

public final class Doctor {
  private final String id;
  private final String name;
  private final Specialty specialty;
  private final WeeklySchedule schedule;
  private final List<LeavePeriod> leave = new ArrayList<>();

  public Doctor(String id, String name, Specialty specialty, WeeklySchedule schedule) {
    if (id == null || id.isBlank()) throw new IllegalArgumentException("Doctor ID required");
    this.id = id;
    this.name = Objects.requireNonNull(name);
    this.specialty = Objects.requireNonNull(specialty);
    this.schedule = Objects.requireNonNull(schedule);
  }

  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public Specialty getSpecialty() {
    return specialty;
  }

  public WeeklySchedule getSchedule() {
    return schedule;
  }

  public boolean available(TimeSlot slot) {
    return schedule.contains(slot)
        && leave.stream().noneMatch(l -> l.includes(slot.getStart().toLocalDate()));
  }

  public void addLeave(LeavePeriod period) {
    leave.add(Objects.requireNonNull(period));
  }
}
