package swe439.clinic;

import static org.junit.jupiter.api.Assertions.*;

import java.time.*;
import java.util.*;
import org.junit.jupiter.api.*;

class ClinicOperationsTest {
  ClinicOperations clinic;
  LocalDateTime start = LocalDateTime.of(2026, 11, 16, 9, 0);

  @BeforeEach
  void setup() {
    clinic = new ClinicOperations();
    WeeklySchedule hours =
        new WeeklySchedule(Set.of(DayOfWeek.MONDAY), LocalTime.of(8, 0), LocalTime.of(17, 0));
    for (String id : List.of("D1", "D2"))
      clinic.addDoctor(new Doctor(id, id, Specialty.GENERAL, hours));
    clinic.addDoctor(new Doctor("D3", "Dentist", Specialty.DENTAL, hours));
    clinic.addRoom(new Room("R1", Set.of(Specialty.GENERAL)));
    clinic.addRoom(new Room("R2", Set.of(Specialty.GENERAL)));
    clinic.addService(new MedicalService("CONSULT", "Consultation", Specialty.GENERAL, 30, 20000));
    clinic.addService(new MedicalService("FOLLOW", "Follow-up", Specialty.GENERAL, 15, 5000));
    for (String id : List.of("P1", "P2"))
      clinic.registerPatient(
          new Patient(
              id,
              id,
              LocalDate.of(2000, 1, 1),
              id + "@example.test",
              new EmergencyContact("Family", "0500"),
              new InsurancePlan("Plan", 8000, 5000)));
  }

  Appointment book() {
    return clinic.book("P1", "D1", "CONSULT", "R1", start);
  }

  String completedEncounter() {
    Appointment a = book();
    clinic.checkIn(a.getId());
    clinic.openEncounter(a.getId());
    clinic.recordNote(a.getId(), "D1", start, "Synthetic encounter note.");
    clinic.completeEncounter(a.getId());
    return a.getId();
  }

  @Test
  void conflictsCoverDoctorPatientAndRoom() {
    book();
    assertThrows(
        IllegalStateException.class, () -> clinic.book("P2", "D1", "CONSULT", "R2", start));
    assertThrows(
        IllegalStateException.class, () -> clinic.book("P1", "D2", "CONSULT", "R2", start));
    assertThrows(
        IllegalStateException.class, () -> clinic.book("P2", "D2", "CONSULT", "R1", start));
    assertEquals(1, clinic.dailyAgenda("D1", start.toLocalDate()).size());
  }

  @Test
  void adjacentVisitsAreAllowedAndCancellationReleasesSlot() {
    Appointment a = book();
    clinic.book("P2", "D1", "CONSULT", "R1", start.plusMinutes(30));
    clinic.cancel(a.getId());
    clinic.book("P1", "D1", "CONSULT", "R1", start);
    assertEquals(60, clinic.bookedMinutes("D1", start.toLocalDate()));
  }

  @Test
  void availabilityChecksHoursLeaveAndSpecialty() {
    assertThrows(
        IllegalStateException.class,
        () -> clinic.book("P1", "D1", "CONSULT", "R1", start.minusHours(2)));
    assertThrows(
        IllegalArgumentException.class, () -> clinic.book("P1", "D3", "CONSULT", "R1", start));
    clinic.grantLeave(
        "D1", new LeavePeriod(start.toLocalDate(), start.toLocalDate(), "Conference"));
    assertThrows(IllegalStateException.class, this::book);
    assertEquals(
        List.of("D2"),
        clinic.availableDoctors(Specialty.GENERAL, new TimeSlot(start, start.plusMinutes(30))));
  }

  @Test
  void failedRescheduleLeavesOriginalCalendarIntact() {
    Appointment a = book();
    clinic.book("P2", "D1", "CONSULT", "R1", start.plusHours(1));
    assertThrows(
        IllegalStateException.class, () -> clinic.reschedule(a.getId(), start.plusHours(1)));
    assertEquals(start, a.getSlot().getStart());
    assertThrows(
        IllegalStateException.class,
        () ->
            clinic.grantLeave(
                "D1", new LeavePeriod(start.toLocalDate(), start.toLocalDate(), "Leave")));
  }

  @Test
  void notesRequireAssignedDoctorAndCompletionRequiresNote() {
    Appointment a = book();
    assertThrows(IllegalStateException.class, () -> clinic.openEncounter(a.getId()));
    clinic.checkIn(a.getId());
    Encounter encounter = clinic.openEncounter(a.getId());
    assertThrows(
        IllegalArgumentException.class,
        () -> clinic.recordNote(a.getId(), "D2", start, "Wrong doctor"));
    assertThrows(IllegalStateException.class, () -> clinic.completeEncounter(a.getId()));
    assertFalse(encounter.isSealed());
    assertEquals(AppointmentStatus.CHECKED_IN, a.getStatus());
    clinic.recordNote(a.getId(), "D1", start, "Visit note");
    clinic.completeEncounter(a.getId());
    assertThrows(
        IllegalStateException.class, () -> clinic.addPerformedService(a.getId(), "FOLLOW", 1));
  }

  @Test
  void quoteMatchesInvoiceWithAdditionalServices() {
    Appointment a = book();
    clinic.checkIn(a.getId());
    clinic.openEncounter(a.getId());
    clinic.addPerformedService(a.getId(), "FOLLOW", 2);
    clinic.recordNote(a.getId(), "D1", start, "Visit note");
    PriceQuote quote = clinic.quoteEncounter(a.getId());
    assertEquals(30000, quote.getSubtotal());
    assertEquals(20000, quote.getInsurer());
    assertEquals(10000, quote.getPatient());
    clinic.completeEncounter(a.getId());
    Invoice i = clinic.issueInvoice(a.getId());
    assertEquals(quote.getPatient(), i.getQuote().getPatient());
    assertEquals(quote.getInsurer(), i.getQuote().getInsurer());
    assertThrows(IllegalStateException.class, () -> clinic.issueInvoice(a.getId()));
  }

  @Test
  void deductibleSelfPayAndRoundingAreSpecified() {
    String id = completedEncounter();
    clinic.changeInsurance("P1", new InsurancePlan("Large deductible", 10000, 25000));
    assertEquals(20000, clinic.quoteEncounter(id).getPatient());
    clinic.changeInsurance("P1", InsurancePlan.selfPay());
    assertEquals(0, clinic.quoteEncounter(id).getInsurer());
    clinic.changeInsurance("P1", new InsurancePlan("Third", 3333, 0));
    assertEquals(6666, clinic.issueInvoice(id).getQuote().getInsurer());
    clinic.changeInsurance("P1", InsurancePlan.selfPay());
    assertEquals(6666, clinic.insurerReceivables());
  }

  @Test
  void partialReceiptsAndRefundsCannotExceedCollectedCash() {
    Invoice i = clinic.issueInvoice(completedEncounter());
    clinic.receivePayment(i.getId(), 3000, start.toLocalDate());
    assertEquals(5000, clinic.invoiceBalance(i.getId()));
    assertThrows(
        IllegalArgumentException.class,
        () -> clinic.receivePayment(i.getId(), 5001, start.toLocalDate()));
    assertThrows(IllegalArgumentException.class, () -> clinic.refund(i.getId(), 3001, "Goodwill"));
    clinic.refund(i.getId(), 1000, "Goodwill");
    assertEquals(2000, clinic.netCollections());
    assertEquals(5000, clinic.patientOutstanding("P1"));
  }

  @Test
  void reminderDeduplicationAndReschedulingInvalidateOldReminder() {
    Appointment a = book();
    assertEquals(1, clinic.queueReminders(start.toLocalDate()));
    assertEquals(0, clinic.queueReminders(start.toLocalDate()));
    clinic.reschedule(a.getId(), start.plusHours(1));
    assertTrue(clinic.pendingReminders().isEmpty());
    assertEquals(1, clinic.queueReminders(start.toLocalDate()));
    assertTrue(clinic.pendingReminders().getFirst().contains("10:00"));
    clinic.cancel(a.getId());
    assertTrue(clinic.pendingReminders().isEmpty());
  }

  @Test
  void waitlistIsFifoAndSuccessfulBookingRemovesEntry() {
    clinic.joinWaitingList("P2", Specialty.GENERAL, start.toLocalDate());
    clinic.joinWaitingList("P1", Specialty.GENERAL, start.toLocalDate());
    assertThrows(
        IllegalStateException.class,
        () -> clinic.joinWaitingList("P1", Specialty.GENERAL, start.toLocalDate()));
    assertEquals(
        List.of("P2", "P1"), clinic.waitingPatients(Specialty.GENERAL, start.toLocalDate()));
    book();
    assertEquals(List.of("P2"), clinic.waitingPatients(Specialty.GENERAL, start.toLocalDate()));
  }

  @Test
  void inactivePatientsCannotBookAndHistoryIsIsolated() {
    completedEncounter();
    assertEquals(1, clinic.patientHistory("P1").size());
    assertTrue(clinic.patientHistory("P2").isEmpty());
    clinic.deactivatePatient("P2");
    assertThrows(
        IllegalStateException.class,
        () -> clinic.book("P2", "D1", "CONSULT", "R1", start.plusHours(1)));
  }

  @Test
  void noShowRequiresElapsedVisitAndDoesNotCreateBill() {
    Appointment a = book();
    assertThrows(IllegalStateException.class, () -> clinic.recordNoShow(a.getId(), start));
    clinic.recordNoShow(a.getId(), start.plusHours(1));
    assertEquals(AppointmentStatus.NO_SHOW, a.getStatus());
    assertThrows(IllegalStateException.class, () -> clinic.openEncounter(a.getId()));
    assertEquals(0, clinic.patientOutstanding("P1"));
  }

  @Test
  void incompleteEncounterCannotBeBilled() {
    Appointment a = book();
    clinic.checkIn(a.getId());
    clinic.openEncounter(a.getId());
    assertThrows(IllegalStateException.class, () -> clinic.issueInvoice(a.getId()));
    assertEquals(0, clinic.netCollections());
  }
}
