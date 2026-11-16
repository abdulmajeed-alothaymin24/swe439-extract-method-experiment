package swe439.library;

import java.time.*;
import java.util.*;

public final class LibraryDemo {
  private LibraryDemo() {}

  public static void main(String[] args) {
    LocalDate day = LocalDate.of(2026, 11, 1);
    LibraryDesk desk = new LibraryDesk();
    Book book =
        new Book(
            "9780134757599",
            "Refactoring",
            new Author("Martin Fowler"),
            new Publisher("Addison-Wesley", "US"),
            "Software");
    desk.catalogue(book);
    desk.addCopy(book.getIsbn(), "COPY-1", new ShelfLocation("A", 2));
    MembershipPolicy policy = new MembershipPolicy(3, 14, 1, 100, 3000);
    desk.register(
        new Member(
            "M1",
            "Sara",
            new ContactDetails("sara@example.test", "0500000001"),
            policy,
            day.plusYears(1)));
    desk.register(
        new Member(
            "M2",
            "Omar",
            new ContactDetails("omar@example.test", "0500000002"),
            policy,
            day.plusYears(1)));
    Loan loan = desk.borrow("COPY-1", "M1", day);
    desk.reserve(book.getIsbn(), "M2", day.plusDays(1));
    System.out.println("Overdue notices queued=" + desk.sendOverdueNotices(day.plusDays(18)));
    System.out.println(desk.returnCopy(loan.getId(), day.plusDays(18)).render());
    System.out.println(desk.pay("M1", desk.balance("M1"), day.plusDays(18)).receipt());
    desk.borrow("COPY-1", "M2", day.plusDays(18));
    desk.setAcquisitionBudget(10000);
    desk.approveAcquisition(
        desk.requestAcquisition(book, new Supplier("Campus Books", Set.of("Software")), 2, 2500));
    System.out.println(desk.report(day.plusDays(18)).render());
    System.out.println("Missing shelf copies=" + desk.audit(Set.of()).missing());
  }
}
