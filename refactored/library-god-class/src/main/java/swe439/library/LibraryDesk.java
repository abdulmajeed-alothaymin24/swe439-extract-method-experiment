package swe439.library;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

/** Original circulation-desk transaction script, retained for the SWE 439 baseline. */
public final class LibraryDesk {
  private final Inventory inventory = new Inventory();
  private final MemberRegistry members = new MemberRegistry();
  private final LoanRegister loans = new LoanRegister();
  private final ReservationQueue reservations = new ReservationQueue();
  private final FineLedger ledger = new FineLedger();
  private final NotificationOutbox outbox = new NotificationOutbox();
  private final List<AcquisitionRequest> acquisitions = new ArrayList<>();
  private long acquisitionBudgetCents;

  public void catalogue(Book book) {
    inventory.addBook(book);
  }

  public void addCopy(String isbn, String barcode, ShelfLocation shelf) {
    Book book = inventory.book(isbn);
    if (book.getCategory().isBlank()) throw new IllegalArgumentException("Category required");
    inventory.addCopy(new BookCopy(barcode, book, shelf));
  }

  public List<Book> search(String term) {
    if (term == null || term.isBlank()) throw new IllegalArgumentException("Search term required");
    List<Book> found = new ArrayList<>();
    for (Book book : inventory.books()) {
      if (book.matches(term) || book.getCategory().equalsIgnoreCase(term)) found.add(book);
    }
    return List.copyOf(found);
  }

  public int availableCopies(String isbn) {
    inventory.book(isbn);
    int count = 0;
    for (BookCopy copy : inventory.copies()) {
      if (copy.getBook().getIsbn().equals(isbn) && copy.isAvailable()) count++;
    }
    return count;
  }

  public void moveCopy(String barcode, ShelfLocation shelf) {
    BookCopy copy = inventory.copy(barcode);
    if (copy.isWithdrawn()) throw new IllegalStateException("Withdrawn copy");
    copy.relocate(shelf);
  }

  public void withdrawCopy(String barcode) {
    inventory.copy(barcode).withdraw();
  }

  public void register(Member member) {
    members.add(member);
  }

  public void updateContact(String memberId, String email, String phone) {
    Member member = members.require(memberId);
    if (member.isSuspended()) throw new IllegalStateException("Suspended member");
    member.getContact().update(email, phone);
  }

  public void extendMembership(String memberId, LocalDate expiry) {
    Member member = members.require(memberId);
    if (member.isSuspended()) throw new IllegalStateException("Suspended member");
    member.extendTo(expiry);
  }

  public void suspend(String memberId) {
    members.require(memberId).suspend();
  }

  public void reinstate(String memberId) {
    if (ledger.balance(memberId) != 0) throw new IllegalStateException("Outstanding penalties");
    members.require(memberId).reinstate();
  }

  public Loan borrow(String barcode, String memberId, LocalDate date) {
    BookCopy copy = inventory.copy(barcode);
    Member member = members.require(memberId);
    validateBorrowingEligibility(copy, member, memberId, date);
    String isbn = copy.getBook().getIsbn();
    Optional<Reservation> first = reservations.first(isbn);
    if (first.isPresent() && !first.get().getMemberId().equals(memberId))
      throw new IllegalStateException("Reserved for another member");
    Loan loan = new Loan(loans.nextId(), copy, member, date);
    copy.checkOut();
    loans.add(loan);
    first.ifPresent(Reservation::complete);
    return loan;
  }

  private void validateBorrowingEligibility(
      BookCopy copy, Member member, String memberId, LocalDate date) {
    if (!member.canBorrowOn(date)) throw new IllegalStateException("Membership inactive");
    if (!copy.isAvailable()) throw new IllegalStateException("Copy unavailable");
    if (ledger.balance(memberId) > 0) throw new IllegalStateException("Outstanding penalties");
    if (loans.openFor(memberId).size() >= member.getPolicy().getMaxLoans())
      throw new IllegalStateException("Loan limit reached");
  }

  public long previewPenalty(String loanId, LocalDate date) {
    Loan loan = loans.require(loanId);
    if (!loan.isOpen() || date.isBefore(loan.getBorrowedOn()))
      throw new IllegalStateException("Invalid return date or closed loan");
    MembershipPolicy policy = loan.getPolicy();
    long lateDays = ChronoUnit.DAYS.between(loan.getDueOn(), date);
    long chargeableDays = Math.max(0, lateDays - policy.getGraceDays());
    long amount = Math.multiplyExact(chargeableDays, policy.getDailyFineCents());
    if (amount > policy.getMaximumFineCents()) {
      amount = policy.getMaximumFineCents();
    }
    if (amount < 0) throw new IllegalStateException("Invalid penalty amount");
    return amount;
  }

  public LoanReceipt returnCopy(String loanId, LocalDate date) {
    Loan loan = loans.require(loanId);
    if (!loan.isOpen() || date.isBefore(loan.getBorrowedOn()))
      throw new IllegalStateException("Invalid return date or closed loan");
    MembershipPolicy policy = loan.getPolicy();
    long lateDays = ChronoUnit.DAYS.between(loan.getDueOn(), date);
    long chargeableDays = Math.max(0, lateDays - policy.getGraceDays());
    long amount = Math.multiplyExact(chargeableDays, policy.getDailyFineCents());
    if (amount > policy.getMaximumFineCents()) {
      amount = policy.getMaximumFineCents();
    }
    if (amount < 0) throw new IllegalStateException("Invalid penalty amount");
    loan.close(date);
    loan.getCopy().checkIn();
    ledger.charge(new Fine(loanId, loan.getMember().getId(), amount));
    return new LoanReceipt(loanId, date, amount);
  }

  public void renew(String loanId, LocalDate date) {
    Loan loan = loans.require(loanId);
    if (!loan.getMember().canBorrowOn(date) || date.isBefore(loan.getBorrowedOn()))
      throw new IllegalStateException("Membership inactive or invalid date");
    if (loan.isOverdue(date)) throw new IllegalStateException("Overdue loan");
    if (reservations.first(loan.getCopy().getBook().getIsbn()).isPresent())
      throw new IllegalStateException("Title has waiting list");
    loan.renew(loan.getPolicy().getLoanDays());
  }

  public List<Loan> loansFor(String memberId) {
    members.require(memberId);
    return loans.openFor(memberId);
  }

  public Reservation reserve(String isbn, String memberId, LocalDate date) {
    inventory.book(isbn);
    Member member = members.require(memberId);
    if (!member.canBorrowOn(date)) throw new IllegalStateException("Inactive member");
    return reservations.add(isbn, memberId, date);
  }

  public void cancelReservation(String reservationId, String memberId) {
    Reservation r = reservations.require(reservationId);
    if (!r.getMemberId().equals(memberId))
      throw new IllegalArgumentException("Reservation owner mismatch");
    r.complete();
  }

  public int waitingCount(String isbn) {
    int count = 0;
    for (Reservation r : reservations.active()) if (r.getIsbn().equals(isbn)) count++;
    return count;
  }

  public long balance(String memberId) {
    members.require(memberId);
    return ledger.balance(memberId);
  }

  public Payment pay(String memberId, long cents, LocalDate date) {
    members.require(memberId);
    Payment payment = new Payment(memberId, cents, date);
    ledger.pay(payment);
    return payment;
  }

  public void setAcquisitionBudget(long cents) {
    if (cents < 0 || !acquisitions.isEmpty())
      throw new IllegalStateException("Budget must be set before requests");
    acquisitionBudgetCents = cents;
  }

  public AcquisitionRequest requestAcquisition(
      Book book, Supplier supplier, int quantity, long unitCostCents) {
    if (!supplier.supplies(book.getCategory()))
      throw new IllegalArgumentException("Supplier does not carry category");
    AcquisitionRequest request = new AcquisitionRequest(book, supplier, quantity, unitCostCents);
    acquisitions.add(request);
    return request;
  }

  public void approveAcquisition(AcquisitionRequest request) {
    if (!acquisitions.contains(request)) throw new IllegalArgumentException("Unknown request");
    if (request.isApproved()) throw new IllegalStateException("Already approved");
    if (request.totalCents() > acquisitionBudgetCents)
      throw new IllegalStateException("Insufficient budget");
    request.approve();
    acquisitionBudgetCents -= request.totalCents();
  }

  public long remainingAcquisitionBudget() {
    return acquisitionBudgetCents;
  }

  public StockAudit audit(Set<String> scanned) {
    Set<String> expected = new HashSet<>();
    for (BookCopy copy : inventory.copies())
      if (copy.isAvailable()) expected.add(copy.getBarcode());
    return new StockAudit(expected, scanned);
  }

  public int sendOverdueNotices(LocalDate date) {
    int added = 0;
    for (Loan loan : loans.all()) {
      if (loan.isOverdue(date)) {
        Member member = loan.getMember();
        OverdueNotice notice =
            new OverdueNotice(
                member.getContact().getEmail(),
                loan.getCopy().getBook().getTitle(),
                loan.getDueOn());
        if (outbox.enqueue(loan.getId() + ":" + date, notice)) added++;
      }
    }
    return added;
  }

  public List<OverdueNotice> noticesFor(String email) {
    return outbox.forEmail(email);
  }

  public List<String> memberDirectory(boolean includeSuspended) {
    List<String> rows = new ArrayList<>();
    for (Member member : members.all()) {
      if (!includeSuspended && member.isSuspended()) continue;
      rows.add(
          member.getId() + ": " + member.getName() + " <" + member.getContact().getEmail() + ">");
    }
    return List.copyOf(rows);
  }

  public LibraryReport report(LocalDate date) {
    int available = 0;
    for (BookCopy copy : inventory.copies()) if (copy.isAvailable()) available++;
    int open = 0;
    int overdue = 0;
    for (Loan loan : loans.all()) {
      if (loan.isOpen()) open++;
      if (loan.isOverdue(date)) overdue++;
    }
    return new LibraryReport(
        inventory.books().size(), available, open, overdue, ledger.collectedCents());
  }
}
