# Event Ticketing System

**AI-generated educational baseline for SWE 439, created with instructor permission as reported in the assignment request. Original version only; Extract Method has not been applied.**

Inventory pools conserve available/held/sold capacity per performance and ticket type. Reservations snapshot basket quantities. Checkout creates immutable orders and ticket price allocations, recorded in an append-only sales journal; individual ticket states gate admission and refunds. This is an in-memory journal, not a persistent or replayable event-sourcing platform.

## Build, test and run (Windows 11 / CMD)

From this project directory with a full JDK 21 and Maven on PATH:

```cmd
java -version
mvn -version
mvn clean verify
java -jar target\event-ticketing-1.0.0-baseline.jar
```

To run the supplied verified JAR without Maven or a network connection:

```cmd
java -jar dist\event-ticketing-1.0.0-baseline.jar
```

Or run `demo.cmd`. The entry point is `swe439.events.EventDemo`. It runs a deterministic end-to-end scenario and prints receipts and status summaries; this package does not contain a GUI or a persistent datastore. Public business workflows can also be exercised from JUnit or other Java code.

Only JUnit is a declared dependency, with test scope. First-time Maven builds need access to Maven Central for JUnit and build plugins. No external services or runtime libraries are needed by the application.

## Domain rules and scope

- Sections use general-admission capacity, not individually numbered seats. Exactly one ticket type occupies each section, and total section capacity cannot exceed the venue's legal capacity.
- Holds last 1–30 minutes and cannot outlive the performance start. Limits are per order, not lifetime per attendee. Basket duplicates are merged; failed multi-pool holds do not reserve partial inventory.
- Expiry is inclusive at expiresAt. Availability includes expired holds until staff call expireReservations(now); this explicit cleanup operation releases them idempotently. Holds guarantee inventory only; the price band and promotion must still be valid at checkout.
- Prices cannot change while any held or sold stock exists for a performance. Existing orders/tickets retain their immutable paid amounts even if later inventory returns to zero.
- Integer cents and basis points determine prices. Promotions discount the base price, capped per order; fees are added afterward. Checkout allocates the exact total discount across tickets proportionally, carrying integer remainder forward so the paid-ticket sum equals the order total.
- Payment is a local recorded tender with a unique reference and exact amount, not a bank/payment integration. Blocked attendees and underage purchasers are rejected.
- At least 48 hours before a performance, the discounted base is refundable; at least 24 hours before, half the discounted base is refundable, rounded down. Later voluntary refunds are rejected. Booking fees are retained. Cancellation permits the full paid amount including fees for unused tickets. Zero-value refunds still close the ticket and return its capacity.
- A cancelled event releases active holds; staff refund purchased tickets explicitly. Used or refunded tickets cannot be admitted/refunded again. Admission is allowed from two hours before to four hours after start and checks the performance ID.
- Times are supplied explicitly for deterministic simulation. This prototype has no wall-clock scheduler, timezone conversion, user authentication, concurrency control or durable storage.

All data is synthetic and stored in memory. These are single-threaded teaching applications, with trusted in-process callers using the coordinating facade. Exposed domain objects are not an authentication/security boundary. Ordinary development helpers and domain objects are part of the original design; the proposed experimental extractions remain unimplemented.

## Validated baseline

- 27 regular production classes, 2 enums, 0 interfaces, 0 records, 0 anonymous classes; one separate JUnit test class.
- 15 executed JUnit tests, zero failures/errors/skips; successful `mvn clean verify` and executable JAR demo.
- PMD 7.29.0: `Possible God Class (WMC=130, ATFD=91, TCC=33.109%)` in `TicketOffice`.
- Selected meaningful clone: 174 tokens at CPD minimum 40, inside `quoteBasket` and `checkout`.
- CK `0.7.1-SNAPSHOT`, pinned commit `8a1ef916d597d33ad619d748b616bb7dbc3f0c36`, metrics collected over production sources only.

Read [SCREENING_REPORT.md](SCREENING_REPORT.md) for exact source locations, manual assessment, metric values and proposed future extractions. [ARCHITECTURE.md](ARCHITECTURE.md) lists the role of every production class. Raw reports and executed command logs are under `baseline/reports`; the root [METRIC_DEFINITIONS.md](../METRIC_DEFINITIONS.md) defines the measurement conventions.

Do not overwrite `baseline/`. Use `..\tools\Validate.ps1` to put repeat analyses in a new `rechecks` directory. The root package README explains how to verify hashes and reproduce all three projects in CMD.
