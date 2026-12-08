package swe439.events;

import java.time.*;
import java.util.*;

public final class EventDemo {
  private EventDemo() {}

  public static void main(String[] args) {
    TicketOffice office = new TicketOffice();
    LocalDateTime now = LocalDateTime.of(2026, 11, 16, 10, 0);
    Event event = new Event("E1", "Campus Technology Forum", "Student Society");
    office.announce(event);
    Performance show =
        new Performance("SHOW1", event, new Venue("Campus Hall", "Dhahran", 100), now.plusDays(5));
    office.schedule(show);
    office.addTicketType(
        "SHOW1",
        new TicketType(
            "GENERAL", "General admission", new Section("MAIN", "Main floor", 100), 0, 10));
    office.setPrice(
        "SHOW1", "GENERAL", new PriceBand(10000, 500, now.minusDays(1), show.getStartsAt()));
    office.register(new Attendee("A1", "Noura", LocalDate.of(2000, 1, 1), "noura@example.test"));
    office.addPromotion(new PromoCode("CAMPUS", 1000, 5000, now.plusDays(4)));
    Basket basket = new Basket().add("GENERAL", 2);
    PricingBreakdown quote = office.quoteBasket("SHOW1", basket, "CAMPUS", now);
    System.out.println(quote.render());
    Reservation hold = office.reserve("SHOW1", "A1", basket, now, 10);
    Order order =
        office.checkout(
            hold.getId(), "A1", "CASH-1", quote.totalCents(), "CAMPUS", now.plusMinutes(1));
    System.out.println(order.render());
    System.out.println(
        office
            .refundTicket(order.getTicketIds().getFirst(), "A1", now.plusHours(1), "Plans changed")
            .render());
    office.admit(order.getTicketIds().get(1), "SHOW1", show.getStartsAt());
    System.out.println(office.salesReport().render());
    System.out.println("Admissions=" + office.totalAdmissions());
  }
}
