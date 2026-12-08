package swe439.events;

import java.time.*;
import java.util.*;

public final class SalesJournal {
  private final Map<String, Order> orders = new LinkedHashMap<>();
  private final Map<String, Ticket> tickets = new LinkedHashMap<>();
  private final Map<String, PaymentRecord> payments = new LinkedHashMap<>();
  private final Map<String, Refund> refunds = new LinkedHashMap<>();

  public String nextOrderId() {
    return "O" + (orders.size() + 1);
  }

  public boolean referenceUsed(String reference) {
    return payments.containsKey(reference);
  }

  public void append(Order order, List<Ticket> issued, PaymentRecord payment) {
    if (orders.containsKey(order.getId())
        || referenceUsed(payment.getReference())
        || !payment.getOrderId().equals(order.getId())
        || payment.getCents() != order.getPricing().totalCents())
      throw new IllegalStateException("Invalid journal entry");
    Set<String> ids = new LinkedHashSet<>();
    for (Ticket ticket : issued)
      if (!ids.add(ticket.getId()) || tickets.containsKey(ticket.getId()))
        throw new IllegalStateException("Duplicate ticket ID");
    if (!ids.equals(new LinkedHashSet<>(order.getTicketIds())))
      throw new IllegalStateException("Ticket list mismatch");
    orders.put(order.getId(), order);
    for (Ticket ticket : issued) tickets.put(ticket.getId(), ticket);
    payments.put(payment.getReference(), payment);
  }

  public Ticket ticket(String id) {
    Ticket t = tickets.get(id);
    if (t == null) throw new IllegalArgumentException("Unknown ticket");
    return t;
  }

  public Order order(String id) {
    Order o = orders.get(id);
    if (o == null) throw new IllegalArgumentException("Unknown order");
    return o;
  }

  public void recordRefund(Refund refund) {
    if (refunds.putIfAbsent(refund.getTicketId(), refund) != null)
      throw new IllegalStateException("Duplicate refund");
  }

  public List<Order> orders() {
    return List.copyOf(orders.values());
  }

  public List<Ticket> tickets() {
    return List.copyOf(tickets.values());
  }

  public List<Refund> refunds() {
    return List.copyOf(refunds.values());
  }

  public long netRevenue() {
    return payments.values().stream().mapToLong(PaymentRecord::getCents).sum()
        - refunds.values().stream().mapToLong(Refund::getCents).sum();
  }
}
