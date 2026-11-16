package swe439.clinic;

import java.time.*;
import java.util.*;

public final class Encounter {
  private final Appointment appointment;
  private final List<ClinicalNote> notes = new ArrayList<>();
  private final List<ServiceLine> lines = new ArrayList<>();
  private boolean sealed;

  public Encounter(Appointment appointment) {
    this.appointment = appointment;
    lines.add(new ServiceLine(appointment.getService(), 1));
  }

  public String getId() {
    return appointment.getId();
  }

  public Appointment getAppointment() {
    return appointment;
  }

  public List<ServiceLine> getLines() {
    return List.copyOf(lines);
  }

  public List<ClinicalNote> getNotes() {
    return List.copyOf(notes);
  }

  public boolean isSealed() {
    return sealed;
  }

  public void addNote(ClinicalNote note) {
    if (sealed) throw new IllegalStateException("Encounter sealed");
    notes.add(Objects.requireNonNull(note));
  }

  public void addLine(ServiceLine line) {
    if (sealed) throw new IllegalStateException("Encounter sealed");
    lines.add(Objects.requireNonNull(line));
  }

  public void seal() {
    if (sealed || notes.isEmpty())
      throw new IllegalStateException("Record at least one note before completion");
    sealed = true;
  }
}
