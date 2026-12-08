package swe439.library;

import java.time.*;
import java.util.*;

public final class LoanRegister {
  private final Map<String, Loan> loans = new LinkedHashMap<>();

  public String nextId() {
    return "L" + (loans.size() + 1);
  }

  public void add(Loan loan) {
    if (loans.putIfAbsent(loan.getId(), loan) != null)
      throw new IllegalArgumentException("Duplicate loan");
  }

  public Loan require(String id) {
    Loan loan = loans.get(id);
    if (loan == null) throw new IllegalArgumentException("Unknown loan");
    return loan;
  }

  public List<Loan> all() {
    return List.copyOf(loans.values());
  }

  public List<Loan> openFor(String memberId) {
    return loans.values().stream()
        .filter(l -> l.isOpen() && l.getMember().getId().equals(memberId))
        .toList();
  }
}
