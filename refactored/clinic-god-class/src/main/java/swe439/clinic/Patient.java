package swe439.clinic;

import java.time.*;
import java.util.*;

public final class Patient {
  private final String id;
  private final String name;
  private final LocalDate birthDate;
  private String email;
  private EmergencyContact emergencyContact;
  private InsurancePlan insurance;
  private boolean active = true;

  public Patient(
      String id,
      String name,
      LocalDate birthDate,
      String email,
      EmergencyContact emergencyContact,
      InsurancePlan insurance) {
    if (id == null || id.isBlank() || name == null || name.isBlank())
      throw new IllegalArgumentException("Patient identity required");
    this.id = id;
    this.name = name;
    this.birthDate = Objects.requireNonNull(birthDate);
    updateEmail(email);
    this.emergencyContact = Objects.requireNonNull(emergencyContact);
    this.insurance = Objects.requireNonNull(insurance);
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

  public InsurancePlan getInsurance() {
    return insurance;
  }

  public EmergencyContact getEmergencyContact() {
    return emergencyContact;
  }

  public boolean isActive() {
    return active;
  }

  public int ageOn(LocalDate date) {
    if (date.isBefore(birthDate)) throw new IllegalArgumentException("Date before birth");
    return Period.between(birthDate, date).getYears();
  }

  public void updateEmail(String value) {
    if (value == null || !value.contains("@")) throw new IllegalArgumentException("Invalid email");
    email = value;
  }

  public void updateInsurance(InsurancePlan plan) {
    insurance = Objects.requireNonNull(plan);
  }

  public void updateEmergencyContact(EmergencyContact value) {
    emergencyContact = Objects.requireNonNull(value);
  }

  public void deactivate() {
    active = false;
  }
}
