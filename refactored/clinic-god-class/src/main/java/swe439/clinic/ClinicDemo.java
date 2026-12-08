package swe439.clinic;

import java.time.*;
import java.util.*;

public final class ClinicDemo {
  private ClinicDemo() {}

  public static void main(String[] args) {
    ClinicOperations clinic = new ClinicOperations();
    WeeklySchedule hours =
        new WeeklySchedule(
            Set.of(DayOfWeek.SUNDAY, DayOfWeek.MONDAY), LocalTime.of(8, 0), LocalTime.of(17, 0));
    clinic.addDoctor(new Doctor("D1", "Dr. Amal", Specialty.GENERAL, hours));
    clinic.addRoom(new Room("101", Set.of(Specialty.GENERAL)));
    clinic.addService(new MedicalService("CONSULT", "Consultation", Specialty.GENERAL, 30, 20000));
    clinic.registerPatient(
        new Patient(
            "P1",
            "Khalid",
            LocalDate.of(2000, 4, 5),
            "khalid@example.test",
            new EmergencyContact("Family", "0500000000"),
            new InsurancePlan("Campus Plan", 8000, 5000)));
    Appointment a = clinic.book("P1", "D1", "CONSULT", "101", LocalDateTime.of(2026, 11, 16, 9, 0));
    clinic.queueReminders(a.getSlot().getStart().toLocalDate());
    System.out.println(clinic.pendingReminders());
    clinic.checkIn(a.getId());
    clinic.openEncounter(a.getId());
    clinic.recordNote(
        a.getId(),
        "D1",
        a.getSlot().getStart(),
        "Demonstration visit completed; synthetic patient.");
    System.out.println(clinic.quoteEncounter(a.getId()).render());
    clinic.completeEncounter(a.getId());
    Invoice invoice = clinic.issueInvoice(a.getId());
    System.out.println(invoice.render());
    System.out.println(
        clinic
            .receivePayment(
                invoice.getId(), invoice.getQuote().getPatient(), LocalDate.of(2026, 11, 16))
            .render());
    System.out.println(
        "Net collections="
            + clinic.netCollections()
            + ", insurer receivables="
            + clinic.insurerReceivables());
  }
}
