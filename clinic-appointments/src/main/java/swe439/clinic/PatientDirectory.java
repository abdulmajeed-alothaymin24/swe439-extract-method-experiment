package swe439.clinic;

import java.time.*;
import java.util.*;

public final class PatientDirectory {
  private final Map<String, Patient> patients = new LinkedHashMap<>();

  public void add(Patient patient) {
    if (patients.putIfAbsent(patient.getId(), patient) != null)
      throw new IllegalArgumentException("Duplicate patient");
  }

  public Patient require(String id) {
    Patient p = patients.get(id);
    if (p == null) throw new IllegalArgumentException("Unknown patient");
    return p;
  }

  public List<Patient> all() {
    return List.copyOf(patients.values());
  }
}
