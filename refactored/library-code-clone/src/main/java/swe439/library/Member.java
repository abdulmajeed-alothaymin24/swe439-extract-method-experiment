package swe439.library;

import java.time.*;
import java.util.*;

public final class Member {
  private final String id;
  private final String name;
  private final ContactDetails contact;
  private final MembershipPolicy policy;
  private LocalDate expiresOn;
  private boolean suspended;

  public Member(
      String id,
      String name,
      ContactDetails contact,
      MembershipPolicy policy,
      LocalDate expiresOn) {
    if (id == null || id.isBlank() || name == null || name.isBlank())
      throw new IllegalArgumentException("Member identity required");
    this.id = id;
    this.name = name;
    this.contact = Objects.requireNonNull(contact);
    this.policy = Objects.requireNonNull(policy);
    this.expiresOn = Objects.requireNonNull(expiresOn);
  }

  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public ContactDetails getContact() {
    return contact;
  }

  public MembershipPolicy getPolicy() {
    return policy;
  }

  public LocalDate getExpiresOn() {
    return expiresOn;
  }

  public boolean isSuspended() {
    return suspended;
  }

  public boolean canBorrowOn(LocalDate date) {
    return !suspended && !date.isAfter(expiresOn);
  }

  public void suspend() {
    suspended = true;
  }

  public void reinstate() {
    suspended = false;
  }

  public void extendTo(LocalDate date) {
    if (!date.isAfter(expiresOn))
      throw new IllegalArgumentException("Extension must advance expiry");
    expiresOn = date;
  }
}
