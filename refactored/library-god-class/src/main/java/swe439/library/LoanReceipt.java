package swe439.library;

import java.time.*;
import java.util.*;

public final class LoanReceipt {
  private final String loanId;
  private final LocalDate returnedOn;
  private final long fineCents;

  public LoanReceipt(String loanId, LocalDate returnedOn, long fineCents) {
    this.loanId = loanId;
    this.returnedOn = returnedOn;
    this.fineCents = fineCents;
  }

  public String getLoanId() {
    return loanId;
  }

  public long getFineCents() {
    return fineCents;
  }

  public String render() {
    return "Return " + loanId + " on " + returnedOn + "; penalty=" + fineCents + " cents";
  }
}
