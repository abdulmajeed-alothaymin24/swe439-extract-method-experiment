package swe439.events;

import java.time.*;
import java.util.*;

/** Original single-threaded box-office coordinator retained as the experimental baseline. */
public final class TicketOffice {
  private final EventCatalog catalog = new EventCatalog();
  private final AttendeeRegistry attendees = new AttendeeRegistry();
  private final InventoryLedger inventory = new InventoryLedger();
  private final Map<String, Reservation> reservations = new LinkedHashMap<>();
  private final Map<String, PromoCode> promotions = new LinkedHashMap<>();
  private final SalesJournal journal = new SalesJournal();
  private final AdmissionScanner scanner = new AdmissionScanner();
  private final RefundPolicy refundPolicy = new RefundPolicy(48, 24);

  public void announce(Event event) {
    catalog.addEvent(event);
  }

  public void schedule(Performance performance) {
    if (performance.getEvent().isCancelled()) throw new IllegalStateException("Cancelled event");
    catalog.schedule(performance);
    inventory.create(performance.getId());
  }

  public void addTicketType(String performanceId, TicketType type) {
    Performance performance = catalog.performance(performanceId);
    if (inventory.allocatedCapacity(performanceId) + type.getSection().getCapacity()
        > performance.getVenue().getLegalCapacity())
      throw new IllegalArgumentException("Venue capacity exceeded");
    catalog.addType(performanceId, type);
    inventory.addType(performanceId, type);
  }

  public void setPrice(String performanceId, String typeId, PriceBand band) {
    if (inventory.held(performanceId) > 0 || inventory.sold(performanceId) > 0)
      throw new IllegalStateException("Prices frozen once inventory allocated");
    catalog.price(performanceId, typeId, band);
  }

  public List<String> listings(String city, LocalDate day) {
    List<String> result = new ArrayList<>();
    for (Performance performance : catalog.performances()) {
      if (!performance.getEvent().isCancelled()
          && performance.getVenue().getCity().equalsIgnoreCase(city)
          && performance.getStartsAt().toLocalDate().equals(day))
        result.add(
            performance.getId()
                + ": "
                + performance.getEvent().getTitle()
                + " @ "
                + performance.getVenue().display());
    }
    return List.copyOf(result);
  }

  public List<String> ticketMenu(String performanceId) {
    List<String> result = new ArrayList<>();
    for (TicketType type : catalog.types(performanceId))
      result.add(type.getId() + " " + type.getLabel() + ", section " + type.getSection().getName());
    return List.copyOf(result);
  }

  public void register(Attendee attendee) {
    attendees.add(attendee);
  }

  public void updateEmail(String attendeeId, String email) {
    attendees.require(attendeeId).updateEmail(email);
  }

  public void block(String attendeeId) {
    attendees.require(attendeeId).block();
  }

  public void unblock(String attendeeId) {
    attendees.require(attendeeId).unblock();
  }

  public List<String> attendeeDirectory(String term) {
    if (term == null) throw new IllegalArgumentException("Search term required");
    List<String> result = new ArrayList<>();
    for (Attendee attendee : attendees.all())
      if (attendee.getName().toLowerCase(Locale.ROOT).contains(term.toLowerCase(Locale.ROOT)))
        result.add(attendee.getId() + ": " + attendee.getName() + " " + attendee.getEmail());
    return List.copyOf(result);
  }

  public void addPromotion(PromoCode promo) {
    if (promotions.putIfAbsent(promo.getCode(), promo) != null)
      throw new IllegalArgumentException("Duplicate promotion");
  }

  public void disablePromotion(String code) {
    PromoCode promo = promotions.get(code);
    if (promo == null) throw new IllegalArgumentException("Unknown promotion");
    promo.disable();
  }

  public List<String> validPromotions(LocalDateTime now) {
    List<String> result = new ArrayList<>();
    for (PromoCode promo : promotions.values())
      if (promo.isValidAt(now)) result.add(promo.getCode());
    return List.copyOf(result);
  }

  public long promotionCap(String code) {
    PromoCode promo = promotions.get(code);
    if (promo == null) throw new IllegalArgumentException("Unknown promotion");
    return promo.getMaximumDiscountCents();
  }

  public int availability(String performanceId, String typeId) {
    return inventory.pool(performanceId, typeId).available();
  }

  public int heldTickets(String performanceId) {
    return inventory.held(performanceId);
  }

  public Reservation reserve(
      String performanceId, String attendeeId, Basket basket, LocalDateTime now, int holdMinutes) {
    Performance performance = catalog.performance(performanceId);
    Attendee attendee = attendees.require(attendeeId);
    if (!performance.canSellAt(now)) throw new IllegalStateException("Performance not on sale");
    if (attendee.isBlocked()) throw new IllegalStateException("Attendee blocked");
    if (holdMinutes < 1
        || holdMinutes > 30
        || now.plusMinutes(holdMinutes).isAfter(performance.getStartsAt()))
      throw new IllegalArgumentException("Invalid hold expiry");
    List<ReservationItem> items = basket.items();
    for (ReservationItem item : items) {
      TicketType type = catalog.type(performanceId, item.getTypeId());
      if (attendee.ageOn(performance.getStartsAt().toLocalDate()) < type.getMinimumAge())
        throw new IllegalStateException("Minimum age not met");
      if (item.getQuantity() > type.getOrderLimit())
        throw new IllegalArgumentException("Per-order ticket limit exceeded");
      if (!catalog.price(performanceId, type.getId()).isOpenAt(now))
        throw new IllegalStateException("Price band closed");
    }
    inventory.hold(performanceId, items);
    Reservation reservation =
        new Reservation(
            "H" + (reservations.size() + 1),
            attendeeId,
            performanceId,
            items,
            now.plusMinutes(holdMinutes));
    reservations.put(reservation.getId(), reservation);
    return reservation;
  }

  public void releaseReservation(String id, String attendeeId) {
    Reservation reservation = requireReservation(id);
    if (!reservation.getAttendeeId().equals(attendeeId))
      throw new IllegalArgumentException("Hold owner mismatch");
    if (reservation.getStatus() != ReservationStatus.HELD)
      throw new IllegalStateException("Hold not active");
    inventory.release(reservation);
    reservation.finish(ReservationStatus.RELEASED);
  }

  public int expireReservations(LocalDateTime now) {
    int count = 0;
    for (Reservation reservation : reservations.values()) {
      if (reservation.getStatus() == ReservationStatus.HELD && reservation.isExpiredAt(now)) {
        inventory.release(reservation);
        reservation.finish(ReservationStatus.EXPIRED);
        count++;
      }
    }
    return count;
  }

  public List<Reservation> attendeeHolds(String attendeeId) {
    attendees.require(attendeeId);
    return reservations.values().stream()
        .filter(
            r -> r.getAttendeeId().equals(attendeeId) && r.getStatus() == ReservationStatus.HELD)
        .toList();
  }

  private Reservation requireReservation(String id) {
    Reservation reservation = reservations.get(id);
    if (reservation == null) throw new IllegalArgumentException("Unknown reservation");
    return reservation;
  }

  public PricingBreakdown quoteBasket(
      String performanceId, Basket basket, String promoCode, LocalDateTime now) {
    List<ReservationItem> items = basket.items();
    if (!catalog.performance(performanceId).canSellAt(now))
      throw new IllegalStateException("Performance not on sale");
    long subtotal = 0;
    long fees = 0;
    for (ReservationItem item : items) {
      PriceBand band = catalog.price(performanceId, item.getTypeId());
      if (!band.isOpenAt(now)) throw new IllegalStateException("Price band closed");
      subtotal =
          Math.addExact(subtotal, Math.multiplyExact(band.getUnitCents(), item.getQuantity()));
      fees = Math.addExact(fees, Math.multiplyExact(band.getBookingFeeCents(), item.getQuantity()));
    }
    long discount = 0;
    if (promoCode != null && !promoCode.isBlank()) {
      PromoCode promo = promotions.get(promoCode);
      if (promo == null || !promo.isValidAt(now))
        throw new IllegalArgumentException("Invalid promotion");
      discount =
          Math.min(
              Math.multiplyExact(subtotal, promo.getDiscountBasisPoints()) / 10000,
              promo.getMaximumDiscountCents());
    }
    return new PricingBreakdown(subtotal, discount, fees);
  }

  public Order checkout(
      String reservationId,
      String attendeeId,
      String reference,
      long tenderedCents,
      String promoCode,
      LocalDateTime now) {
    Reservation reservation = requireReservation(reservationId);
    if (!reservation.getAttendeeId().equals(attendeeId))
      throw new IllegalArgumentException("Hold owner mismatch");
    if (reservation.getStatus() != ReservationStatus.HELD || reservation.isExpiredAt(now))
      throw new IllegalStateException("Hold closed or expired");
    if (attendees.require(attendeeId).isBlocked())
      throw new IllegalStateException("Attendee blocked");
    String performanceId = reservation.getPerformanceId();
    if (!catalog.performance(performanceId).canSellAt(now))
      throw new IllegalStateException("Performance not on sale");
    if (reference == null || reference.isBlank() || journal.referenceUsed(reference))
      throw new IllegalArgumentException("Missing or reused payment reference");
    List<ReservationItem> items = reservation.getItems();
    long subtotal = 0;
    long fees = 0;
    for (ReservationItem item : items) {
      PriceBand band = catalog.price(performanceId, item.getTypeId());
      if (!band.isOpenAt(now)) throw new IllegalStateException("Price band closed");
      subtotal =
          Math.addExact(subtotal, Math.multiplyExact(band.getUnitCents(), item.getQuantity()));
      fees = Math.addExact(fees, Math.multiplyExact(band.getBookingFeeCents(), item.getQuantity()));
    }
    long discount = 0;
    if (promoCode != null && !promoCode.isBlank()) {
      PromoCode promo = promotions.get(promoCode);
      if (promo == null || !promo.isValidAt(now))
        throw new IllegalArgumentException("Invalid promotion");
      discount =
          Math.min(
              Math.multiplyExact(subtotal, promo.getDiscountBasisPoints()) / 10000,
              promo.getMaximumDiscountCents());
    }
    PricingBreakdown pricing = new PricingBreakdown(subtotal, discount, fees);
    if (tenderedCents != pricing.totalCents())
      throw new IllegalArgumentException("Payment must match quoted total");
    String orderId = journal.nextOrderId();
    List<OrderLine> lines = new ArrayList<>();
    List<Ticket> tickets =
        allocateTickets(orderId, performanceId, attendeeId, items, lines, subtotal, discount);
    Order order =
        new Order(
            orderId,
            reservationId,
            attendeeId,
            lines,
            tickets.stream().map(Ticket::getId).toList(),
            pricing);
    PaymentRecord payment = new PaymentRecord(reference, orderId, tenderedCents, now);
    journal.append(order, tickets, payment);
    inventory.commit(reservation);
    reservation.finish(ReservationStatus.CONVERTED);
    return order;
  }

  private List<Ticket> allocateTickets(
      String orderId,
      String performanceId,
      String attendeeId,
      List<ReservationItem> items,
      List<OrderLine> lines,
      long subtotal,
      long discount) {
    List<Ticket> tickets = new ArrayList<>();
    long remainingDiscount = discount;
    long remainingBase = subtotal;
    for (ReservationItem item : items) {
      OrderLine line =
          new OrderLine(
              item.getTypeId(), item.getQuantity(), catalog.price(performanceId, item.getTypeId()));
      lines.add(line);
      for (int i = 0; i < line.getQuantity(); i++) {
        long share =
            remainingBase == 0
                ? 0
                : Math.multiplyExact(remainingDiscount, line.getUnitCents()) / remainingBase;
        remainingDiscount -= share;
        remainingBase -= line.getUnitCents();
        tickets.add(
            new Ticket(
                orderId + "-T" + (tickets.size() + 1),
                orderId,
                performanceId,
                line.getTypeId(),
                attendeeId,
                line.getUnitCents() - share,
                line.getFeeCents()));
      }
    }
    return tickets;
  }

  public List<Order> ordersFor(String attendeeId) {
    attendees.require(attendeeId);
    return journal.orders().stream().filter(o -> o.getAttendeeId().equals(attendeeId)).toList();
  }

  public List<String> orderReceipt(String orderId) {
    Order order = journal.order(orderId);
    List<String> result = new ArrayList<>();
    result.add(order.render());
    for (OrderLine line : order.getLines())
      result.add(line.getTypeId() + " x" + line.getQuantity() + " gross=" + line.grossCents());
    return List.copyOf(result);
  }

  public Ticket ticket(String id) {
    return journal.ticket(id);
  }

  public Refund refundTicket(String ticketId, String attendeeId, LocalDateTime now, String reason) {
    Ticket ticket = journal.ticket(ticketId);
    if (!ticket.getAttendeeId().equals(attendeeId))
      throw new IllegalArgumentException("Ticket owner mismatch");
    Performance performance = catalog.performance(ticket.getPerformanceId());
    long amount = refundPolicy.amount(ticket, performance, now);
    Refund refund = new Refund(ticketId, amount, now, reason);
    journal.recordRefund(refund);
    ticket.refund();
    inventory.pool(performance.getId(), ticket.getTypeId()).returnSold();
    return refund;
  }

  public void cancelEvent(String eventId) {
    Event event = catalog.event(eventId);
    event.cancel();
    for (Reservation reservation : reservations.values()) {
      if (reservation.getStatus() == ReservationStatus.HELD
          && catalog
              .performance(reservation.getPerformanceId())
              .getEvent()
              .getId()
              .equals(eventId)) {
        inventory.release(reservation);
        reservation.finish(ReservationStatus.RELEASED);
      }
    }
  }

  public void admit(String ticketId, String performanceId, LocalDateTime now) {
    scanner.scan(journal.ticket(ticketId), catalog.performance(performanceId), now);
  }

  public int totalAdmissions() {
    return scanner.getAdmissions();
  }

  public List<String> admissionManifest(String performanceId) {
    List<String> result = new ArrayList<>();
    for (Ticket ticket : journal.tickets())
      if (ticket.getPerformanceId().equals(performanceId)
          && ticket.getStatus() != TicketStatus.REFUNDED)
        result.add(ticket.getId() + ": " + ticket.getAttendeeId() + " " + ticket.getStatus());
    return List.copyOf(result);
  }

  public List<String> refundRegister() {
    return journal.refunds().stream().map(Refund::render).toList();
  }

  public long netRevenue() {
    return journal.netRevenue();
  }

  public SalesReport salesReport() {
    int active = 0;
    int refunded = 0;
    for (Ticket ticket : journal.tickets()) {
      if (ticket.getStatus() == TicketStatus.REFUNDED) refunded++;
      else active++;
    }
    return new SalesReport(journal.orders().size(), active, refunded, journal.netRevenue());
  }
}
