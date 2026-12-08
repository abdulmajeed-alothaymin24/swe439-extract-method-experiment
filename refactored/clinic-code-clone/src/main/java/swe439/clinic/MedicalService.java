package swe439.clinic;

import java.time.*;
import java.util.*;

public final class MedicalService {
  private final String code;
  private final String description;
  private final Specialty specialty;
  private final int minutes;
  private final long priceCents;

  public MedicalService(
      String code, String description, Specialty specialty, int minutes, long priceCents) {
    if (code == null
        || code.isBlank()
        || minutes < 1
        || minutes > 480
        || priceCents < 0
        || priceCents > 100000000) throw new IllegalArgumentException("Invalid service");
    this.code = code;
    this.description = Objects.requireNonNull(description);
    this.specialty = Objects.requireNonNull(specialty);
    this.minutes = minutes;
    this.priceCents = priceCents;
  }

  public String getCode() {
    return code;
  }

  public String getDescription() {
    return description;
  }

  public Specialty getSpecialty() {
    return specialty;
  }

  public int getMinutes() {
    return minutes;
  }

  public long getPriceCents() {
    return priceCents;
  }
}
