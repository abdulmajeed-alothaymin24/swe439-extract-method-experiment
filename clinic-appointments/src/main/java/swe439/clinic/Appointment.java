package swe439.clinic;

import java.time.*;
import java.util.*;

public final class Appointment {
  private final String id;
  private final Patient patient;
  private final Doctor doctor;
  private final Room room;
  private final MedicalService service;
  private TimeSlot slot;
  private AppointmentStatus status = AppointmentStatus.BOOKED;

  public Appointment(
      String id, Patient patient, Doctor doctor, Room room, MedicalService service, TimeSlot slot) {
    this.id = id;
    this.patient = patient;
    this.doctor = doctor;
    this.room = room;
    this.service = service;
    this.slot = slot;
  }

  public String getId() {
    return id;
  }

  public Patient getPatient() {
    return patient;
  }

  public Doctor getDoctor() {
    return doctor;
  }

  public Room getRoom() {
    return room;
  }

  public MedicalService getService() {
    return service;
  }

  public TimeSlot getSlot() {
    return slot;
  }

  public AppointmentStatus getStatus() {
    return status;
  }

  public boolean occupiesCalendar() {
    return status != AppointmentStatus.CANCELLED && status != AppointmentStatus.NO_SHOW;
  }

  public void checkIn() {
    if (status != AppointmentStatus.BOOKED) throw new IllegalStateException("Not booked");
    status = AppointmentStatus.CHECKED_IN;
  }

  public void cancel() {
    if (status != AppointmentStatus.BOOKED)
      throw new IllegalStateException("Only booked appointments can cancel");
    status = AppointmentStatus.CANCELLED;
  }

  public void noShow() {
    if (status != AppointmentStatus.BOOKED) throw new IllegalStateException("Not booked");
    status = AppointmentStatus.NO_SHOW;
  }

  public void complete() {
    if (status != AppointmentStatus.CHECKED_IN) throw new IllegalStateException("Not checked in");
    status = AppointmentStatus.COMPLETED;
  }

  public void reschedule(TimeSlot value) {
    if (status != AppointmentStatus.BOOKED) throw new IllegalStateException("Not booked");
    slot = Objects.requireNonNull(value);
  }
}
