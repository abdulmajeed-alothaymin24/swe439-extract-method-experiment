# Library Management System

**AI-generated educational baseline for SWE 439, created with instructor permission as reported in the assignment request. Original version only; Extract Method has not been applied.**

A circulation-desk transaction script coordinates specialized in-memory registers. Loans retain their borrowing policy; title-level FIFO reservations and a separate financial ledger control borrowing. Physical copies have their own inventory state.

## Build, test and run (Windows 11 / CMD)

From this project directory with a full JDK 21 and Maven on PATH:

```cmd
java -version
mvn -version
mvn clean verify
java -jar target\library-management-1.0.0-baseline.jar
```

To run the supplied verified JAR without Maven or a network connection:

```cmd
java -jar dist\library-management-1.0.0-baseline.jar
```

Or run `demo.cmd`. The entry point is `swe439.library.LibraryDemo`. It runs a deterministic end-to-end scenario and prints receipts and status summaries; this package does not contain a GUI or a persistent datastore. Public business workflows can also be exercised from JUnit or other Java code.

Only JUnit is a declared dependency, with test scope. First-time Maven builds need access to Maven Central for JUnit and build plugins. No external services or runtime libraries are needed by the application.

## Domain rules and scope

- All money is integer cents in one fictional currency. No floating-point billing.
- A loan is due after the member policy's number of days. Grace days apply after the due date, then a daily fee capped per loan. Renewal extends the due date, at most twice, and is rejected for overdue loans or titles with a waiting list.
- Active membership includes the expiry date. Suspensions, outstanding penalties and per-member loan limits block borrowing. Title reservations are fulfilled FIFO by the next successful borrow.
- A penalty preview is read-only. Returning closes a loan and posts one charge. Partial payments are allowed; overpayments and duplicate returns are rejected.
- Acquisition approval reserves budget; receiving ordered stock is outside this small application's workflow. Shelf audits compare available, nonwithdrawn copies with supplied scans.
- Notices are queued in memory, deduplicated per loan/date, and never sent over a network.

All data is synthetic and stored in memory. These are single-threaded teaching applications, with trusted in-process callers using the coordinating facade. Exposed domain objects are not an authentication/security boundary. Ordinary development helpers and domain objects are part of the original design; the proposed experimental extractions remain unimplemented.

## Validated baseline

- 26 regular production classes, 0 enums, 0 interfaces, 0 records, 0 anonymous classes; one separate JUnit test class.
- 11 executed JUnit tests, zero failures/errors/skips; successful `mvn clean verify` and executable JAR demo.
- PMD 7.29.0: `Possible God Class (WMC=109, ATFD=67, TCC=31.724%)` in `LibraryDesk`.
- Selected meaningful clone: 131 tokens at CPD minimum 40, inside `previewPenalty` and `returnCopy`.
- CK `0.7.1-SNAPSHOT`, pinned commit `8a1ef916d597d33ad619d748b616bb7dbc3f0c36`, metrics collected over production sources only.

Read [SCREENING_REPORT.md](SCREENING_REPORT.md) for exact source locations, manual assessment, metric values and proposed future extractions. [ARCHITECTURE.md](ARCHITECTURE.md) lists the role of every production class. Raw reports and executed command logs are under `baseline/reports`; the root [METRIC_DEFINITIONS.md](../METRIC_DEFINITIONS.md) defines the measurement conventions.

Do not overwrite `baseline/`. Use `..\tools\Validate.ps1` to put repeat analyses in a new `rechecks` directory. The root package README explains how to verify hashes and reproduce all three projects in CMD.
