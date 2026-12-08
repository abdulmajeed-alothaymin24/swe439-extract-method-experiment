package swe439.library;

import java.time.*;
import java.util.*;

public final class FineLedger {
  private final Map<String, Fine> fines = new LinkedHashMap<>();
  private final List<Payment> payments = new ArrayList<>();

  public void charge(Fine fine) {
    if (fines.putIfAbsent(fine.getLoanId(), fine) != null)
      throw new IllegalStateException("Loan already charged");
  }

  public long balance(String memberId) {
    return fines.values().stream()
            .filter(f -> f.getMemberId().equals(memberId))
            .mapToLong(Fine::getCents)
            .sum()
        - payments.stream()
            .filter(p -> p.getMemberId().equals(memberId))
            .mapToLong(Payment::getCents)
            .sum();
  }

  public void pay(Payment payment) {
    if (payment.getCents() > balance(payment.getMemberId()))
      throw new IllegalArgumentException("Overpayment");
    payments.add(payment);
  }

  public long collectedCents() {
    return payments.stream().mapToLong(Payment::getCents).sum();
  }

  public List<Fine> charges() {
    return List.copyOf(fines.values());
  }
}
