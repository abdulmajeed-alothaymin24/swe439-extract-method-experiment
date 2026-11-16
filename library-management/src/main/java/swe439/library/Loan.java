package swe439.library;

import java.time.*;
import java.util.*;

public final class Loan {
  private final String id;
  private final BookCopy copy;
  private final Member member;
  private final LocalDate borrowedOn;
  private final MembershipPolicy policy;
  private LocalDate dueOn;
  private LocalDate returnedOn;
  private int renewals;

  public Loan(String id, BookCopy copy, Member member, LocalDate borrowedOn) {
    this.id = id;
    this.copy = copy;
    this.member = member;
    this.borrowedOn = borrowedOn;
    this.policy = member.getPolicy();
    this.dueOn = borrowedOn.plusDays(policy.getLoanDays());
  }

  public String getId() {
    return id;
  }

  public BookCopy getCopy() {
    return copy;
  }

  public Member getMember() {
    return member;
  }

  public MembershipPolicy getPolicy() {
    return policy;
  }

  public LocalDate getBorrowedOn() {
    return borrowedOn;
  }

  public LocalDate getDueOn() {
    return dueOn;
  }

  public boolean isOpen() {
    return returnedOn == null;
  }

  public int getRenewals() {
    return renewals;
  }

  public boolean isOverdue(LocalDate date) {
    return isOpen() && date.isAfter(dueOn);
  }

  public void close(LocalDate date) {
    if (!isOpen() || date.isBefore(borrowedOn)) throw new IllegalStateException("Invalid return");
    returnedOn = date;
  }

  public void renew(int days) {
    if (!isOpen() || renewals >= 2 || days < 1) throw new IllegalStateException("Cannot renew");
    dueOn = dueOn.plusDays(days);
    renewals++;
  }
}
