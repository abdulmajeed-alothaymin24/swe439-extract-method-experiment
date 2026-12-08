package swe439.clinic;

import java.time.*;
import java.util.*;

public final class EmergencyContact {
  private final String name;
  private final String phone;

  public EmergencyContact(String name, String phone) {
    if (name == null || name.isBlank() || phone == null || phone.isBlank())
      throw new IllegalArgumentException("Emergency contact required");
    this.name = name;
    this.phone = phone;
  }

  public String getName() {
    return name;
  }

  public String getPhone() {
    return phone;
  }

  public String display() {
    return name + ": " + phone;
  }
}
