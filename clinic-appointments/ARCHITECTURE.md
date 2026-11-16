# Architecture and class inventory

A calendar aggregate enforces doctor, patient and room conflicts using half-open time intervals. Appointment states gate clinical encounters. Completed encounters produce immutable invoice snapshots, while receipts and goodwill refunds are stored in a separate billing ledger.

The common God Class smell is part of subject selection. Each class below has a domain responsibility used by the application, its demonstration or tests. No shared generic application engine or renamed business implementation is used across the three projects.

| Regular class | Responsibility |
|---|---|
| `Appointment` | Booked/check-in/completed visit lifecycle |
| `BillingLedger` | Invoices, receipts, refunds and outstanding balances |
| `ClinicDemo` | Executable encounter-to-payment scenario |
| `ClinicOperations` | Overloaded administrative/clinical/billing facade |
| `ClinicalNote` | Dated attributed encounter text |
| `CreditNote` | Bounded goodwill refund record |
| `Doctor` | Specialty, weekly availability and leave |
| `DoctorRoster` | Doctor identity uniqueness and lookup |
| `EmergencyContact` | Validated emergency contact value |
| `Encounter` | Performed services, notes and sealing state |
| `InsurancePlan` | Immutable encounter coverage and deductible rules |
| `Invoice` | Immutable encounter billing snapshot |
| `LeavePeriod` | Inclusive unavailable dates |
| `MedicalService` | Service duration, specialty and price |
| `Patient` | Patient identity, age, contact and eligibility |
| `PatientDirectory` | Patient identity uniqueness and lookup |
| `PriceQuote` | Balanced insurer/patient allocation |
| `Receipt` | Dated positive patient receipt |
| `Reminder` | Addressed appointment reminder content |
| `ReminderQueue` | Idempotent reminder storage and invalidation |
| `Room` | Specialty-specific room capability |
| `ScheduleBook` | Calendar aggregate and conflict validation |
| `ServiceCatalog` | Service code uniqueness and lookup |
| `ServiceLine` | Immutable performed quantity/price snapshot |
| `TimeSlot` | Same-day interval and overlap calculation |
| `WaitingListEntry` | Requested specialty/date for a patient |
| `WeeklySchedule` | Day/time eligibility for a visit |

Additional production enums: `AppointmentStatus`, `Specialty`.

All regular production classes are top-level concrete classes. The entry point counts as one regular class. Test and instrumentation code are outside the production measurement directory.
