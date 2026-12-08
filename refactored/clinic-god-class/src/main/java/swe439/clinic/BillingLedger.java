package swe439.clinic;

import java.time.*;
import java.util.*;

public final class BillingLedger {
  private final Map<String, Invoice> invoices = new LinkedHashMap<>();
  private final List<Receipt> receipts = new ArrayList<>();
  private final List<CreditNote> refunds = new ArrayList<>();

  public String nextId() {
    return "I" + (invoices.size() + 1);
  }

  public void post(Invoice invoice) {
    if (invoices.values().stream()
        .anyMatch(i -> i.getEncounterId().equals(invoice.getEncounterId())))
      throw new IllegalStateException("Encounter already billed");
    if (invoices.putIfAbsent(invoice.getId(), invoice) != null)
      throw new IllegalArgumentException("Duplicate invoice");
  }

  public Invoice require(String id) {
    Invoice i = invoices.get(id);
    if (i == null) throw new IllegalArgumentException("Unknown invoice");
    return i;
  }

  public long paid(String id) {
    return receipts.stream()
        .filter(r -> r.getInvoiceId().equals(id))
        .mapToLong(Receipt::getCents)
        .sum();
  }

  public long balance(String id) {
    return require(id).getQuote().getPatient() - paid(id);
  }

  public void receive(Receipt receipt) {
    if (receipt.getCents() > balance(receipt.getInvoiceId()))
      throw new IllegalArgumentException("Overpayment");
    receipts.add(receipt);
  }

  public void refund(CreditNote credit) {
    require(credit.getInvoiceId());
    long already =
        refunds.stream()
            .filter(r -> r.getInvoiceId().equals(credit.getInvoiceId()))
            .mapToLong(CreditNote::getCents)
            .sum();
    if (credit.getCents() > paid(credit.getInvoiceId()) - already)
      throw new IllegalArgumentException("Refund exceeds receipts");
    refunds.add(credit);
  }

  public long netCollected() {
    return receipts.stream().mapToLong(Receipt::getCents).sum()
        - refunds.stream().mapToLong(CreditNote::getCents).sum();
  }

  public List<Invoice> all() {
    return List.copyOf(invoices.values());
  }
}
