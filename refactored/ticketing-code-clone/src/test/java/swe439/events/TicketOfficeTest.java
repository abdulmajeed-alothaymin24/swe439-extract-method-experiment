package swe439.events;

import static org.junit.jupiter.api.Assertions.*;

import java.time.*;
import java.util.*;
import org.junit.jupiter.api.*;

class TicketOfficeTest {
  TicketOffice office;
  Event event;
  LocalDateTime now = LocalDateTime.of(2026, 11, 16, 10, 0);
  LocalDateTime show = now.plusDays(5);

  @BeforeEach
  void setup() {
    office = new TicketOffice();
    event = new Event("E", "Forum", "Society");
    office.announce(event);
    office.schedule(new Performance("S", event, new Venue("Hall", "Dhahran", 10), show));
    office.addTicketType(
        "S", new TicketType("GA", "General", new Section("FLOOR", "Floor", 6), 0, 6));
    office.addTicketType(
        "S", new TicketType("VIP", "VIP", new Section("BALCONY", "Balcony", 4), 18, 4));
    office.setPrice("S", "GA", new PriceBand(10001, 500, now.minusDays(1), show));
    office.setPrice("S", "VIP", new PriceBand(20003, 1000, now.minusDays(1), show));
    office.register(new Attendee("A1", "Sara", LocalDate.of(2000, 1, 1), "sara@example.test"));
    office.register(new Attendee("A2", "Omar", LocalDate.of(2015, 1, 1), "omar@example.test"));
    office.addPromotion(new PromoCode("TEN", 1000, 999999, show));
  }

  Order buy(Basket basket, String ref, String promo) {
    PricingBreakdown quote = office.quoteBasket("S", basket, promo, now);
    Reservation r = office.reserve("S", "A1", basket, now, 10);
    return office.checkout(r.getId(), "A1", ref, quote.totalCents(), promo, now.plusMinutes(1));
  }

  @Test
  void holdsAndOrdersConserveInventory() {
    Reservation r = office.reserve("S", "A1", new Basket().add("GA", 2), now, 10);
    assertEquals(4, office.availability("S", "GA"));
    assertEquals(2, office.heldTickets("S"));
    Order order = office.checkout(r.getId(), "A1", "PAY1", 21002, null, now.plusMinutes(1));
    assertEquals(0, office.heldTickets("S"));
    assertEquals(4, office.availability("S", "GA"));
    assertEquals(2, order.getTicketIds().size());
    assertThrows(
        IllegalStateException.class,
        () -> office.checkout(r.getId(), "A1", "PAY2", 21002, null, now.plusMinutes(2)));
  }

  @Test
  void multiPoolFailureDoesNotPartiallyReserve() {
    office.reserve("S", "A1", new Basket().add("VIP", 4), now, 10);
    assertThrows(
        IllegalStateException.class,
        () -> office.reserve("S", "A1", new Basket().add("GA", 2).add("VIP", 1), now, 10));
    assertEquals(6, office.availability("S", "GA"));
    assertEquals(4, office.heldTickets("S"));
  }

  @Test
  void expiryIsInclusiveAndCleanupIdempotent() {
    Reservation r = office.reserve("S", "A1", new Basket().add("GA", 2), now, 10);
    assertThrows(
        IllegalStateException.class,
        () -> office.checkout(r.getId(), "A1", "PAY", 21002, null, now.plusMinutes(10)));
    assertEquals(0, office.expireReservations(now.plusMinutes(9)));
    assertEquals(1, office.expireReservations(now.plusMinutes(10)));
    assertEquals(0, office.expireReservations(now.plusMinutes(11)));
    assertEquals(6, office.availability("S", "GA"));
    assertEquals(ReservationStatus.EXPIRED, r.getStatus());
  }

  @Test
  void onlyOwnerMayReleaseOrCheckout() {
    Reservation r = office.reserve("S", "A1", new Basket().add("GA", 1), now, 10);
    assertThrows(IllegalArgumentException.class, () -> office.releaseReservation(r.getId(), "A2"));
    assertThrows(
        IllegalArgumentException.class,
        () -> office.checkout(r.getId(), "A2", "PAY", 10501, null, now.plusMinutes(1)));
    office.releaseReservation(r.getId(), "A1");
    assertEquals(6, office.availability("S", "GA"));
  }

  @Test
  void pricingClonePathsAndDiscountAllocationAgree() {
    Basket basket = new Basket().add("GA", 3).add("VIP", 2);
    PricingBreakdown quote = office.quoteBasket("S", basket, "TEN", now);
    assertEquals(70009, quote.getSubtotal());
    assertEquals(7000, quote.getDiscount());
    assertEquals(3500, quote.getFees());
    Order order = buy(basket, "PAY", "TEN");
    assertEquals(quote.totalCents(), order.getPricing().totalCents());
    long ticketSum =
        order.getTicketIds().stream().map(office::ticket).mapToLong(Ticket::paidCents).sum();
    assertEquals(quote.totalCents(), ticketSum);
    for (String id : order.getTicketIds()) assertTrue(office.ticket(id).getNetBaseCents() >= 0);
  }

  @Test
  void paymentMismatchAndDuplicateReferenceKeepHoldIntact() {
    buy(new Basket().add("GA", 1), "PAY", null);
    Reservation r = office.reserve("S", "A1", new Basket().add("GA", 1), now, 10);
    assertThrows(
        IllegalArgumentException.class,
        () -> office.checkout(r.getId(), "A1", "PAY", 10501, null, now.plusMinutes(1)));
    assertThrows(
        IllegalArgumentException.class,
        () -> office.checkout(r.getId(), "A1", "NEW", 1, null, now.plusMinutes(1)));
    assertEquals(ReservationStatus.HELD, r.getStatus());
    assertEquals(1, office.heldTickets("S"));
    assertEquals(10501, office.netRevenue());
  }

  @Test
  void refundsUseDiscountedBaseAndReleaseExactlyOneTicket() {
    Order order = buy(new Basket().add("GA", 2), "PAY", "TEN");
    String id = order.getTicketIds().getFirst();
    Ticket ticket = office.ticket(id);
    long revenue = office.netRevenue();
    Refund refund = office.refundTicket(id, "A1", show.minusHours(48), "Changed plans");
    assertEquals(ticket.getNetBaseCents(), refund.getCents());
    assertEquals(revenue - refund.getCents(), office.netRevenue());
    assertEquals(5, office.availability("S", "GA"));
    assertEquals(TicketStatus.REFUNDED, ticket.getStatus());
    assertThrows(IllegalStateException.class, () -> office.refundTicket(id, "A1", now, "Again"));
    assertEquals(5, office.availability("S", "GA"));
  }

  @Test
  void partialRefundBoundaryAndClosedWindow() {
    Order order = buy(new Basket().add("GA", 2), "PAY", null);
    assertEquals(
        5000,
        office
            .refundTicket(order.getTicketIds().getFirst(), "A1", show.minusHours(24), "Partial")
            .getCents());
    assertThrows(
        IllegalStateException.class,
        () ->
            office.refundTicket(
                order.getTicketIds().get(1), "A1", show.minusHours(24).plusSeconds(1), "Too late"));
  }

  @Test
  void cancellationReleasesHoldsAndRefundsFullPaidAmount() {
    Order order = buy(new Basket().add("GA", 1), "PAY", "TEN");
    office.reserve("S", "A1", new Basket().add("VIP", 2), now, 10);
    office.cancelEvent("E");
    assertEquals(0, office.heldTickets("S"));
    assertTrue(office.listings("Dhahran", show.toLocalDate()).isEmpty());
    assertThrows(
        IllegalStateException.class,
        () -> office.reserve("S", "A1", new Basket().add("GA", 1), now, 10));
    assertEquals(
        order.getPricing().totalCents(),
        office
            .refundTicket(
                order.getTicketIds().getFirst(), "A1", show.minusHours(1), "Event cancelled")
            .getCents());
    assertEquals(0, office.netRevenue());
  }

  @Test
  void admissionRejectsDuplicateRefundedAndWrongPerformance() {
    Order order = buy(new Basket().add("GA", 2), "PAY", null);
    String first = order.getTicketIds().getFirst();
    office.admit(first, "S", show);
    assertEquals(1, office.totalAdmissions());
    assertThrows(IllegalStateException.class, () -> office.admit(first, "S", show));
    assertThrows(
        IllegalStateException.class, () -> office.refundTicket(first, "A1", now, "Used ticket"));
    String second = order.getTicketIds().get(1);
    office.refundTicket(second, "A1", now, "Unused");
    assertThrows(IllegalStateException.class, () -> office.admit(second, "S", show));
    office.schedule(new Performance("OTHER", event, new Venue("Other", "Dhahran", 10), show));
    assertThrows(IllegalArgumentException.class, () -> office.admit(first, "OTHER", show));
  }

  @Test
  void restrictionsAndBlockedAttendeesAreEnforced() {
    assertThrows(
        IllegalStateException.class,
        () -> office.reserve("S", "A2", new Basket().add("VIP", 1), now, 10));
    assertThrows(
        IllegalArgumentException.class,
        () -> office.reserve("S", "A1", new Basket().add("GA", 7), now, 10));
    office.block("A1");
    assertThrows(
        IllegalStateException.class,
        () -> office.reserve("S", "A1", new Basket().add("GA", 1), now, 10));
    assertEquals(6, office.availability("S", "GA"));
  }

  @Test
  void promotionsCapacityAndPriceFreezeAreValidated() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            office.addTicketType(
                "S", new TicketType("EXTRA", "Extra", new Section("EXTRA", "Overflow", 1), 0, 1)));
    assertEquals(
        1000, office.quoteBasket("S", new Basket().add("GA", 1), "TEN", now).getDiscount());
    office.disablePromotion("TEN");
    assertThrows(
        IllegalArgumentException.class,
        () -> office.quoteBasket("S", new Basket().add("GA", 1), "TEN", now));
    office.reserve("S", "A1", new Basket().add("GA", 1), now, 10);
    assertThrows(
        IllegalStateException.class,
        () -> office.setPrice("S", "GA", new PriceBand(1, 0, now, show)));
  }

  @Test
  void basketMergesItemsAndReservationSnapshotsStayStable() {
    Basket basket = new Basket().add("GA", 1).add("GA", 1);
    Reservation r = office.reserve("S", "A1", basket, now, 10);
    basket.add("GA", 1);
    assertEquals(2, r.getItems().getFirst().getQuantity());
    assertEquals(1, r.getItems().size());
    assertThrows(IllegalArgumentException.class, () -> new Basket().add("GA", 100).add("VIP", 1));
  }

  @Test
  void reportsReceiptsAndManifestTrackRefunds() {
    Order order = buy(new Basket().add("GA", 2), "PAY", null);
    office.refundTicket(order.getTicketIds().getFirst(), "A1", now, "Unused");
    assertEquals(1, office.salesReport().getActiveTickets());
    assertEquals(1, office.salesReport().getRefundedTickets());
    assertEquals(2, office.orderReceipt(order.getId()).size());
    assertEquals(1, office.admissionManifest("S").size());
    assertEquals(1, office.refundRegister().size());
    assertEquals(1, office.ordersFor("A1").size());
  }

  @Test
  void freeTicketsAndFullDiscountDoNotProduceNegativeRefunds() {
    office.setPrice("S", "GA", new PriceBand(0, 0, now.minusDays(1), show));
    office.addPromotion(new PromoCode("FREE", 10000, 999999, show));
    Order order = buy(new Basket().add("GA", 1).add("VIP", 1), "PAY", "FREE");
    assertEquals(1000, order.getPricing().totalCents());
    long refunds = 0;
    for (String id : order.getTicketIds())
      refunds += office.refundTicket(id, "A1", now, "Unused").getCents();
    assertEquals(0, refunds);
    assertEquals(1000, office.netRevenue());
  }
}
