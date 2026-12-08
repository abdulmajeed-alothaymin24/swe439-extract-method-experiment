package swe439.clinic;

import java.time.*;
import java.util.*;

public final class DoctorRoster {
  private final Map<String, Doctor> doctors = new LinkedHashMap<>();

  public void add(Doctor doctor) {
    if (doctors.putIfAbsent(doctor.getId(), doctor) != null)
      throw new IllegalArgumentException("Duplicate doctor");
  }

  public Doctor require(String id) {
    Doctor d = doctors.get(id);
    if (d == null) throw new IllegalArgumentException("Unknown doctor");
    return d;
  }

  public List<Doctor> all() {
    return List.copyOf(doctors.values());
  }
}
