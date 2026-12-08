package swe439.clinic;

import java.time.*;
import java.util.*;

public final class ScheduleBook {
  private final Map<String, Appointment> appointments = new LinkedHashMap<>();

  public String nextId() {
    return "A" + (appointments.size() + 1);
  }

  public Appointment require(String id) {
    Appointment a = appointments.get(id);
    if (a == null) throw new IllegalArgumentException("Unknown appointment");
    return a;
  }

  public List<Appointment> all() {
    return List.copyOf(appointments.values());
  }

  public void validate(Doctor doctor, Patient patient, Room room, TimeSlot slot, String ignoreId) {
    if (!doctor.available(slot))
      throw new IllegalStateException("Outside doctor's hours or on leave");
    for (Appointment other : appointments.values()) {
      if (other.getId().equals(ignoreId)
          || !other.occupiesCalendar()
          || !other.getSlot().overlaps(slot)) continue;
      if (other.getDoctor().getId().equals(doctor.getId())
          || other.getPatient().getId().equals(patient.getId())
          || other.getRoom().getNumber().equals(room.getNumber()))
        throw new IllegalStateException("Doctor, patient, or room conflict");
    }
  }

  public void book(Appointment appointment) {
    validate(
        appointment.getDoctor(),
        appointment.getPatient(),
        appointment.getRoom(),
        appointment.getSlot(),
        "");
    if (appointments.putIfAbsent(appointment.getId(), appointment) != null)
      throw new IllegalArgumentException("Duplicate appointment");
  }
}
