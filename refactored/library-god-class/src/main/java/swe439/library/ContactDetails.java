package swe439.library;

import java.time.*;
import java.util.*;

public final class ContactDetails {
  private String email;
  private String phone;

  public ContactDetails(String email, String phone) {
    update(email, phone);
  }

  public void update(String email, String phone) {
    if (email == null || !email.contains("@") || phone == null || phone.isBlank())
      throw new IllegalArgumentException("Invalid contact");
    this.email = email;
    this.phone = phone;
  }

  public String getEmail() {
    return email;
  }

  public String getPhone() {
    return phone;
  }
}
