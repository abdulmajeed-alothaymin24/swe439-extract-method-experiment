package swe439.library;

import java.time.*;
import java.util.*;

public final class MembershipPolicy {
  private final int maxLoans;
  private final int loanDays;
  private final int graceDays;
  private final long dailyFineCents;
  private final long maximumFineCents;

  public MembershipPolicy(
      int maxLoans, int loanDays, int graceDays, long dailyFineCents, long maximumFineCents) {
    if (maxLoans < 1 || loanDays < 1 || graceDays < 0 || dailyFineCents < 0 || maximumFineCents < 0)
      throw new IllegalArgumentException("Invalid borrowing policy");
    this.maxLoans = maxLoans;
    this.loanDays = loanDays;
    this.graceDays = graceDays;
    this.dailyFineCents = dailyFineCents;
    this.maximumFineCents = maximumFineCents;
  }

  public int getMaxLoans() {
    return maxLoans;
  }

  public int getLoanDays() {
    return loanDays;
  }

  public int getGraceDays() {
    return graceDays;
  }

  public long getDailyFineCents() {
    return dailyFineCents;
  }

  public long getMaximumFineCents() {
    return maximumFineCents;
  }
}
