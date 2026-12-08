package swe439.clinic;

import java.time.*;
import java.util.*;

/** Original back-office workflow facade; no experimental refactoring has been applied. */
public final class ClinicOperations {
  private final PatientDirectory patients = new PatientDirectory();
  private final DoctorRoster doctors = new DoctorRoster();
  private final ServiceCatalog services = new ServiceCatalog();
  private final Map<String, Room> rooms = new LinkedHashMap<>();
  private final ScheduleBook calendar = new ScheduleBook();
  private final Map<String, Encounter> encounters = new LinkedHashMap<>();
  private final BillingLedger billing = new BillingLedger();
  private final List<WaitingListEntry> waiting = new ArrayList<>();
  private final ReminderQueue reminders = new ReminderQueue();

  public void registerPatient(Patient patient) {
    patients.add(patient);
  }

  public void updatePatientEmail(String id, String email) {
    patients.require(id).updateEmail(email);
  }

  public void changeInsurance(String id, InsurancePlan insurance) {
    patients.require(id).updateInsurance(insurance);
  }

  public void changeEmergencyContact(String id, EmergencyContact contact) {
    patients.require(id).updateEmergencyContact(contact);
  }

  public void deactivatePatient(String id) {
    patients.require(id).deactivate();
  }

  public List<String> patientDirectory(String term) {
    if (term == null) throw new IllegalArgumentException("Search term required");
    List<String> result = new ArrayList<>();
    for (Patient patient : patients.all()) {
      if (patient.isActive()
          && patient.getName().toLowerCase(Locale.ROOT).contains(term.toLowerCase(Locale.ROOT)))
        result.add(patient.getId() + " " + patient.getName() + " " + patient.getEmail());
    }
    return List.copyOf(result);
  }

  public void addDoctor(Doctor doctor) {
    doctors.add(doctor);
  }

  public void addService(MedicalService service) {
    services.add(service);
  }

  public void addRoom(Room room) {
    if (rooms.putIfAbsent(room.getNumber(), room) != null)
      throw new IllegalArgumentException("Duplicate room");
  }

  public List<String> serviceMenu(Specialty specialty) {
    List<String> result = new ArrayList<>();
    for (MedicalService service : services.all())
      if (service.getSpecialty() == specialty)
        result.add(
            service.getCode() + " " + service.getDescription() + " " + service.getPriceCents());
    return List.copyOf(result);
  }

  public List<String> availableDoctors(Specialty specialty, TimeSlot slot) {
    List<String> result = new ArrayList<>();
    for (Doctor doctor : doctors.all()) {
      if (doctor.getSpecialty() == specialty && doctor.available(slot)) {
        boolean busy = false;
        for (Appointment appointment : calendar.all())
          if (appointment.occupiesCalendar()
              && appointment.getDoctor().getId().equals(doctor.getId())
              && appointment.getSlot().overlaps(slot)) busy = true;
        if (!busy) result.add(doctor.getId());
      }
    }
    return List.copyOf(result);
  }

  public void grantLeave(String doctorId, LeavePeriod leave) {
    Doctor doctor = doctors.require(doctorId);
    for (Appointment appointment : calendar.all()) {
      if (appointment.occupiesCalendar()
          && appointment.getDoctor().getId().equals(doctorId)
          && leave.includes(appointment.getSlot().getStart().toLocalDate()))
        throw new IllegalStateException("Move appointments before granting leave");
    }
    doctor.addLeave(leave);
  }

  public Appointment book(
      String patientId,
      String doctorId,
      String serviceCode,
      String roomNumber,
      LocalDateTime start) {
    Patient patient = patients.require(patientId);
    Doctor doctor = doctors.require(doctorId);
    MedicalService service = services.require(serviceCode);
    Room room = rooms.get(roomNumber);
    validateBookingEligibility(patient, doctor, service, room, start);
    TimeSlot slot = new TimeSlot(start, start.plusMinutes(service.getMinutes()));
    Appointment appointment =
        new Appointment(calendar.nextId(), patient, doctor, room, service, slot);
    calendar.book(appointment);
    waiting.removeIf(
        w ->
            w.getPatientId().equals(patientId)
                && w.matches(service.getSpecialty(), start.toLocalDate()));
    return appointment;
  }

  private void validateBookingEligibility(
      Patient patient, Doctor doctor, MedicalService service, Room room, LocalDateTime start) {
    if (!patient.isActive()) throw new IllegalStateException("Inactive patient");
    patient.ageOn(start.toLocalDate());
    if (doctor.getSpecialty() != service.getSpecialty())
      throw new IllegalArgumentException("Doctor specialty mismatch");
    if (room == null || !room.supports(service.getSpecialty()))
      throw new IllegalArgumentException("Room capability mismatch");
  }

  public void reschedule(String id, LocalDateTime start) {
    Appointment appointment = calendar.require(id);
    if (appointment.getStatus() != AppointmentStatus.BOOKED)
      throw new IllegalStateException("Only booked visits can move");
    TimeSlot slot = new TimeSlot(start, start.plusMinutes(appointment.getService().getMinutes()));
    calendar.validate(
        appointment.getDoctor(), appointment.getPatient(), appointment.getRoom(), slot, id);
    appointment.reschedule(slot);
    reminders.removeAppointment(id);
  }

  public void cancel(String id) {
    calendar.require(id).cancel();
    reminders.removeAppointment(id);
  }

  public void checkIn(String id) {
    calendar.require(id).checkIn();
    reminders.removeAppointment(id);
  }

  public void recordNoShow(String id, LocalDateTime now) {
    Appointment appointment = calendar.require(id);
    if (now.isBefore(appointment.getSlot().getEnd()))
      throw new IllegalStateException("Visit has not ended");
    appointment.noShow();
    reminders.removeAppointment(id);
  }

  public List<Appointment> dailyAgenda(String doctorId, LocalDate day) {
    doctors.require(doctorId);
    return calendar.all().stream()
        .filter(
            a ->
                a.occupiesCalendar()
                    && a.getDoctor().getId().equals(doctorId)
                    && a.getSlot().getStart().toLocalDate().equals(day))
        .sorted(Comparator.comparing(a -> a.getSlot().getStart()))
        .toList();
  }

  public Encounter openEncounter(String appointmentId) {
    Appointment appointment = calendar.require(appointmentId);
    if (appointment.getStatus() != AppointmentStatus.CHECKED_IN)
      throw new IllegalStateException("Check in first");
    if (encounters.containsKey(appointmentId))
      throw new IllegalStateException("Encounter already exists");
    Encounter encounter = new Encounter(appointment);
    encounters.put(appointmentId, encounter);
    return encounter;
  }

  public void recordNote(String encounterId, String doctorId, LocalDateTime at, String text) {
    Encounter encounter = requireEncounter(encounterId);
    if (!encounter.getAppointment().getDoctor().getId().equals(doctorId))
      throw new IllegalArgumentException("Only assigned doctor may record notes");
    encounter.addNote(new ClinicalNote(doctorId, at, text));
  }

  public void addPerformedService(String encounterId, String code, int quantity) {
    Encounter encounter = requireEncounter(encounterId);
    MedicalService service = services.require(code);
    if (service.getSpecialty() != encounter.getAppointment().getDoctor().getSpecialty())
      throw new IllegalArgumentException("Service specialty mismatch");
    encounter.addLine(new ServiceLine(service, quantity));
  }

  public void completeEncounter(String encounterId) {
    Encounter encounter = requireEncounter(encounterId);
    if (encounter.getAppointment().getStatus() != AppointmentStatus.CHECKED_IN)
      throw new IllegalStateException("Visit not checked in");
    encounter.seal();
    encounter.getAppointment().complete();
  }

  public List<String> patientHistory(String patientId) {
    patients.require(patientId);
    List<String> result = new ArrayList<>();
    for (Encounter encounter : encounters.values())
      if (encounter.getAppointment().getPatient().getId().equals(patientId))
        for (ClinicalNote note : encounter.getNotes()) result.add(note.render());
    return List.copyOf(result);
  }

  private Encounter requireEncounter(String id) {
    Encounter encounter = encounters.get(id);
    if (encounter == null) throw new IllegalArgumentException("Unknown encounter");
    return encounter;
  }

  public PriceQuote quoteEncounter(String encounterId) {
    Encounter encounter = requireEncounter(encounterId);
    InsurancePlan insurance = encounter.getAppointment().getPatient().getInsurance();
    long subtotal = 0;
    for (ServiceLine line : encounter.getLines()) {
      subtotal = Math.addExact(subtotal, line.totalCents());
    }
    long eligible = Math.max(0, subtotal - insurance.getEncounterDeductibleCents());
    long insurer = Math.multiplyExact(eligible, insurance.getCoverageBasisPoints()) / 10000;
    long patient = subtotal - insurer;
    if (patient < 0 || insurer < 0) throw new IllegalStateException("Unbalanced billing");
    return new PriceQuote(subtotal, insurer, patient);
  }

  public Invoice issueInvoice(String encounterId) {
    Encounter encounter = requireEncounter(encounterId);
    if (!encounter.isSealed()) throw new IllegalStateException("Complete encounter before billing");
    InsurancePlan insurance = encounter.getAppointment().getPatient().getInsurance();
    long subtotal = 0;
    for (ServiceLine line : encounter.getLines()) {
      subtotal = Math.addExact(subtotal, line.totalCents());
    }
    long eligible = Math.max(0, subtotal - insurance.getEncounterDeductibleCents());
    long insurer = Math.multiplyExact(eligible, insurance.getCoverageBasisPoints()) / 10000;
    long patient = subtotal - insurer;
    if (patient < 0 || insurer < 0) throw new IllegalStateException("Unbalanced billing");
    Invoice invoice =
        new Invoice(
            billing.nextId(),
            encounterId,
            encounter.getAppointment().getPatient().getId(),
            encounter.getLines(),
            new PriceQuote(subtotal, insurer, patient));
    billing.post(invoice);
    return invoice;
  }

  public Receipt receivePayment(String invoiceId, long cents, LocalDate date) {
    Receipt receipt = new Receipt(invoiceId, cents, date);
    billing.receive(receipt);
    return receipt;
  }

  public CreditNote refund(String invoiceId, long cents, String reason) {
    CreditNote note = new CreditNote(invoiceId, cents, reason);
    billing.refund(note);
    return note;
  }

  public long invoiceBalance(String invoiceId) {
    return billing.balance(invoiceId);
  }

  public long netCollections() {
    return billing.netCollected();
  }

  public long patientOutstanding(String patientId) {
    patients.require(patientId);
    long outstanding = 0;
    for (Invoice invoice : billing.all())
      if (invoice.getPatientId().equals(patientId))
        outstanding = Math.addExact(outstanding, billing.balance(invoice.getId()));
    return outstanding;
  }

  public long insurerReceivables() {
    long total = 0;
    for (Invoice invoice : billing.all())
      total = Math.addExact(total, invoice.getQuote().getInsurer());
    return total;
  }

  public void joinWaitingList(String patientId, Specialty specialty, LocalDate day) {
    if (!patients.require(patientId).isActive())
      throw new IllegalStateException("Inactive patient");
    if (waiting.stream()
        .anyMatch(w -> w.getPatientId().equals(patientId) && w.matches(specialty, day)))
      throw new IllegalStateException("Already waiting");
    waiting.add(new WaitingListEntry(patientId, specialty, day));
  }

  public List<String> waitingPatients(Specialty specialty, LocalDate day) {
    List<String> result = new ArrayList<>();
    for (WaitingListEntry entry : waiting)
      if (entry.matches(specialty, day)) result.add(entry.getPatientId());
    return List.copyOf(result);
  }

  public int queueReminders(LocalDate day) {
    int count = 0;
    for (Appointment appointment : calendar.all()) {
      if (appointment.getStatus() == AppointmentStatus.BOOKED
          && appointment.getSlot().getStart().toLocalDate().equals(day)) {
        Reminder reminder =
            new Reminder(
                appointment.getId(),
                appointment.getPatient().getEmail(),
                appointment.getSlot().getStart());
        if (reminders.add(appointment.getId() + ":" + appointment.getSlot().getStart(), reminder))
          count++;
      }
    }
    return count;
  }

  public List<String> pendingReminders() {
    return reminders.all().stream().map(Reminder::render).toList();
  }

  public long bookedMinutes(String doctorId, LocalDate day) {
    long total = 0;
    for (Appointment appointment : dailyAgenda(doctorId, day))
      total += appointment.getSlot().minutes();
    return total;
  }
}
