package swe439.library;

import static org.junit.jupiter.api.Assertions.*;

import java.time.*;
import java.util.*;
import org.junit.jupiter.api.*;

class LibraryDeskTest {
  LibraryDesk desk;
  LocalDate day = LocalDate.of(2026, 11, 1);
  Book book;

  @BeforeEach
  void setup() {
    desk = new LibraryDesk();
    book =
        new Book(
            "ISBN-1",
            "Clean Code",
            new Author("Robert Martin"),
            new Publisher("Prentice", "US"),
            "Software");
    desk.catalogue(book);
    desk.addCopy("ISBN-1", "C1", new ShelfLocation("A", 1));
    desk.addCopy("ISBN-1", "C2", new ShelfLocation("A", 2));
    for (String id : List.of("M1", "M2", "M3"))
      desk.register(
          new Member(
              id,
              id,
              new ContactDetails(id + "@example.test", "0500"),
              new MembershipPolicy(1, 14, 1, 100, 1000),
              day.plusYears(1)));
  }

  @Test
  void borrowAndReturnUpdateAvailability() {
    Loan loan = desk.borrow("C1", "M1", day);
    assertEquals(day.plusDays(14), loan.getDueOn());
    assertEquals(1, desk.availableCopies("ISBN-1"));
    assertEquals(0, desk.returnCopy(loan.getId(), day.plusDays(14)).getFineCents());
    assertEquals(2, desk.availableCopies("ISBN-1"));
    assertThrows(
        IllegalStateException.class, () -> desk.returnCopy(loan.getId(), day.plusDays(15)));
    assertEquals(2, desk.availableCopies("ISBN-1"));
  }

  @Test
  void rejectsDoubleBorrowAndLimitWithoutMutating() {
    desk.borrow("C1", "M1", day);
    assertThrows(IllegalStateException.class, () -> desk.borrow("C1", "M2", day));
    assertThrows(IllegalStateException.class, () -> desk.borrow("C2", "M1", day));
    assertEquals(1, desk.availableCopies("ISBN-1"));
    assertEquals(0, desk.loansFor("M2").size());
  }

  @Test
  void reservationIsFifoAndConsumedOnlyOnSuccessfulBorrow() {
    desk.reserve("ISBN-1", "M2", day);
    Reservation r = desk.reserve("ISBN-1", "M3", day);
    assertThrows(IllegalStateException.class, () -> desk.borrow("C1", "M1", day));
    desk.borrow("C1", "M2", day);
    assertEquals(1, desk.waitingCount("ISBN-1"));
    assertThrows(IllegalArgumentException.class, () -> desk.cancelReservation(r.getId(), "M1"));
    desk.cancelReservation(r.getId(), "M3");
    assertEquals(0, desk.waitingCount("ISBN-1"));
  }

  @Test
  void previewAndPostedFineAgreeAtGraceAndCapBoundaries() {
    for (int days : List.of(14, 15, 16, 20, 30)) {
      setup();
      Loan loan = desk.borrow("C1", "M1", day);
      long expected = Math.min(1000, Math.max(0, days - 15) * 100L);
      assertEquals(expected, desk.previewPenalty(loan.getId(), day.plusDays(days)));
      assertEquals(expected, desk.returnCopy(loan.getId(), day.plusDays(days)).getFineCents());
      assertEquals(expected, desk.balance("M1"));
    }
  }

  @Test
  void partialPaymentAndOverpaymentPreserveBalance() {
    Loan loan = desk.borrow("C1", "M1", day);
    desk.returnCopy(loan.getId(), day.plusDays(20));
    desk.pay("M1", 200, day.plusDays(20));
    assertEquals(300, desk.balance("M1"));
    assertThrows(IllegalArgumentException.class, () -> desk.pay("M1", 301, day.plusDays(20)));
    assertThrows(IllegalStateException.class, () -> desk.borrow("C2", "M1", day.plusDays(20)));
    assertEquals(300, desk.balance("M1"));
  }

  @Test
  void renewalCannotBypassWaitingListOrLimit() {
    Loan loan = desk.borrow("C1", "M1", day);
    desk.renew(loan.getId(), day.plusDays(1));
    desk.renew(loan.getId(), day.plusDays(2));
    assertThrows(IllegalStateException.class, () -> desk.renew(loan.getId(), day.plusDays(3)));
    assertEquals(day.plusDays(42), loan.getDueOn());
    setup();
    String id = desk.borrow("C1", "M1", day).getId();
    desk.reserve("ISBN-1", "M2", day);
    assertThrows(IllegalStateException.class, () -> desk.renew(id, day.plusDays(1)));
  }

  @Test
  void suspendedAndExpiredMembersCannotBorrow() {
    desk.suspend("M1");
    assertThrows(IllegalStateException.class, () -> desk.borrow("C1", "M1", day));
    assertThrows(IllegalStateException.class, () -> desk.borrow("C1", "M2", day.plusYears(2)));
    desk.reinstate("M1");
    desk.borrow("C1", "M1", day);
    assertEquals(1, desk.memberDirectory(false).stream().filter(s -> s.startsWith("M1:")).count());
  }

  @Test
  void noticesAreIdempotentPerLoanAndDay() {
    desk.borrow("C1", "M1", day);
    assertEquals(1, desk.sendOverdueNotices(day.plusDays(20)));
    assertEquals(0, desk.sendOverdueNotices(day.plusDays(20)));
    assertEquals(1, desk.noticesFor("M1@example.test").size());
  }

  @Test
  void acquisitionBudgetApprovalIsAtomic() {
    desk.setAcquisitionBudget(1000);
    Supplier supplier = new Supplier("Books", Set.of("Software"));
    AcquisitionRequest request = desk.requestAcquisition(book, supplier, 2, 300);
    desk.approveAcquisition(request);
    assertEquals(400, desk.remainingAcquisitionBudget());
    assertThrows(IllegalStateException.class, () -> desk.approveAcquisition(request));
    AcquisitionRequest expensive = desk.requestAcquisition(book, supplier, 2, 500);
    assertThrows(IllegalStateException.class, () -> desk.approveAcquisition(expensive));
    assertFalse(expensive.isApproved());
    assertEquals(400, desk.remainingAcquisitionBudget());
  }

  @Test
  void catalogueAuditAndWithdrawalReflectPhysicalStock() {
    assertEquals(1, desk.search("martin").size());
    assertThrows(IllegalArgumentException.class, () -> desk.catalogue(book));
    desk.moveCopy("C2", new ShelfLocation("B", 3));
    desk.withdrawCopy("C2");
    StockAudit audit = desk.audit(Set.of("GHOST"));
    assertEquals(Set.of("C1"), audit.missing());
    assertEquals(Set.of("GHOST"), audit.unexpected());
    assertEquals(1, desk.report(day).getAvailable());
  }

  @Test
  void invalidReturnDateLeavesLoanOpen() {
    Loan loan = desk.borrow("C1", "M1", day);
    assertThrows(
        IllegalStateException.class, () -> desk.returnCopy(loan.getId(), day.minusDays(1)));
    assertTrue(loan.isOpen());
    assertEquals(1, desk.availableCopies("ISBN-1"));
  }
}
