package swe439.clinic;

import java.time.*;
import java.util.*;

public final class WaitingListEntry {
  private final String patientId;
  private final Specialty specialty;
  private final LocalDate preferredDate;

  public WaitingListEntry(String patientId, Specialty specialty, LocalDate preferredDate) {
    this.patientId = patientId;
    this.specialty = specialty;
    this.preferredDate = preferredDate;
  }

  public String getPatientId() {
    return patientId;
  }

  public Specialty getSpecialty() {
    return specialty;
  }

  public LocalDate getPreferredDate() {
    return preferredDate;
  }

  public boolean matches(Specialty value, LocalDate day) {
    return specialty == value && preferredDate.equals(day);
  }
}
