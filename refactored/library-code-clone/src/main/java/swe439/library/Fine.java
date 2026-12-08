package swe439.library;

import java.time.*;
import java.util.*;

public final class Fine {
  private final String loanId;
  private final String memberId;
  private final long cents;

  public Fine(String loanId, String memberId, long cents) {
    if (cents < 0) throw new IllegalArgumentException("Negative fine");
    this.loanId = loanId;
    this.memberId = memberId;
    this.cents = cents;
  }

  public String getLoanId() {
    return loanId;
  }

  public String getMemberId() {
    return memberId;
  }

  public long getCents() {
    return cents;
  }
}
