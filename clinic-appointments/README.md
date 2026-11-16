# Clinic Appointment System

**AI-generated educational baseline for SWE 439, created with instructor permission as reported in the assignment request. Original version only; Extract Method has not been applied.**

A calendar aggregate enforces doctor, patient and room conflicts using half-open time intervals. Appointment states gate clinical encounters. Completed encounters produce immutable invoice snapshots, while receipts and goodwill refunds are stored in a separate billing ledger.

## Build, test and run (Windows 11 / CMD)

From this project directory with a full JDK 21 and Maven on PATH:

```cmd
java -version
mvn -version
mvn clean verify
java -jar target\clinic-appointments-1.0.0-baseline.jar
```

To run the supplied verified JAR without Maven or a network connection:

```cmd
java -jar dist\clinic-appointments-1.0.0-baseline.jar
```

Or run `demo.cmd`. The entry point is `swe439.clinic.ClinicDemo`. It runs a deterministic end-to-end scenario and prints receipts and status summaries; this package does not contain a GUI or a persistent datastore. Public business workflows can also be exercised from JUnit or other Java code.

Only JUnit is a declared dependency, with test scope. First-time Maven builds need access to Maven Central for JUnit and build plugins. No external services or runtime libraries are needed by the application.

## Domain rules and scope

- Booking slots are half-open: a 09:00–09:30 visit can be followed by a 09:30 visit. Doctor hours/leave, service specialty, room capability, active patient status and overlapping doctor/patient/room allocations are checked.
- A visit proceeds BOOKED → CHECKED_IN → COMPLETED. Cancellation and no-show are allowed from BOOKED; a no-show requires its scheduled end time to have elapsed. These are administrative workflow operations, not a real-time clock or an authentication system.
- An encounter requires check-in and at least one note before sealing. Only the assigned doctor ID can record a note through the facade. Additional performed services do not extend the appointment slot.
- Money is integer cents. Insurance is a simplified fictional plan: a deductible applies to each encounter, then coverage basis points are applied to the eligible subtotal with integer division rounding down. It is not an annual accumulated deductible or real insurance claim engine.
- Quotes use current insurance. The posted invoice snapshots its allocation and is unaffected by later insurance changes. Insurer receivables are recorded; insurer payment collection is outside scope.
- Partial patient receipts are supported. CreditNote represents a goodwill cash refund bounded by received cash; it reduces net collections without reopening the original invoice balance. It is not an accounting reversal of the visit's service charge.
- The waiting list preserves insertion order and records requests; staff choose whom to book. Reminders are queued in memory, invalidated on rescheduling/cancellation/check-in and never transmitted.

All data is synthetic and stored in memory. These are single-threaded teaching applications, with trusted in-process callers using the coordinating facade. Exposed domain objects are not an authentication/security boundary. Ordinary development helpers and domain objects are part of the original design; the proposed experimental extractions remain unimplemented.

## Validated baseline

- 27 regular production classes, 2 enums, 0 interfaces, 0 records, 0 anonymous classes; one separate JUnit test class.
- 13 executed JUnit tests, zero failures/errors/skips; successful `mvn clean verify` and executable JAR demo.
- PMD 7.29.0: `Possible God Class (WMC=109, ATFD=92, TCC=19.820%)` in `ClinicOperations`.
- Selected meaningful clone: 104 tokens at CPD minimum 40, inside `quoteEncounter` and `issueInvoice`.
- CK `0.7.1-SNAPSHOT`, pinned commit `8a1ef916d597d33ad619d748b616bb7dbc3f0c36`, metrics collected over production sources only.

Read [SCREENING_REPORT.md](SCREENING_REPORT.md) for exact source locations, manual assessment, metric values and proposed future extractions. [ARCHITECTURE.md](ARCHITECTURE.md) lists the role of every production class. Raw reports and executed command logs are under `baseline/reports`; the root [METRIC_DEFINITIONS.md](../METRIC_DEFINITIONS.md) defines the measurement conventions.

Do not overwrite `baseline/`. Use `..\tools\Validate.ps1` to put repeat analyses in a new `rechecks` directory. The root package README explains how to verify hashes and reproduce all three projects in CMD.
