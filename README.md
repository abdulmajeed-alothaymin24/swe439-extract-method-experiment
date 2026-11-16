# SWE 439 — Extract Method Refactoring Experiment

Three independent, **AI-generated Java 21 teaching applications** prepared as the *original, pre-refactoring baselines* for SWE 439 Software Quality Engineering at KFUPM. The experiment examines how applying **Extract Method** to **God Class** and **Code Clone** code smells affects **coupling (CBO), cohesion (LCOM2), and lines of code (LOC)**. It does **not** assume that refactoring improves these metrics.

**Academic transparency:** The student has confirmed with Dr. Niazi that AI assistance, generated applications, and automated analysis tools are permitted for this assignment. These are instructor-permitted, purpose-built experimental subjects—not independently evolved third-party open-source projects. See [AI_DISCLOSURE.md](AI_DISCLOSURE.md). The written project guidelines also permit students' own code if the minimum class count is met.

**Status:** Original baselines frozen; **no Extract Method refactorings have been applied**. Milestone 1 is due **21 November 2026**. Formal research design and the submission spreadsheet are separate deliverables; the validated applications do not by themselves constitute a complete Milestone 1 submission.

## Experimental subjects and validation

| Application | Regular production classes | Additional enums | JUnit tests | PMD God Class | Selected CPD clone (min. 40 tokens) |
|---|---:|---:|---:|---|---:|
| [Library Management System](library-management/README.md) | 26 | 0 | **11/11 passed** | `LibraryDesk` | 131 tokens |
| [Clinic Appointment System](clinic-appointments/README.md) | 27 | 2 | **13/13 passed** | `ClinicOperations` | 104 tokens |
| [Event Ticketing System](event-ticketing/README.md) | 27 | 2 | **15/15 passed** | `TicketOffice` | 174 tokens |

All three applications are separate Maven projects with executable JARs and no required database, external service, or hardware. The original Linux validation on **15 November 2026** compiled and executed each project and demo, ran all 39 JUnit tests successfully, and recorded PMD/CPD and metric reports. The student subsequently ran `clean test` independently on **Windows with Java 21 and Maven 3.9.16**, obtaining **39 passed, zero failures/errors/skips**, across the three projects. Those Windows terminal results were confirmed in the project discussion; **the bundled validation logs are from the original Linux runs**, not fabricated Windows log files.

Class counts exclude tests, interfaces, enums, records, and anonymous/nested classes. The project-specific screening reports contain the original PMD findings and exact CPD source locations. Detector warnings are candidates for manual interpretation, not proof that a design problem is eliminated by Extract Method.

## Quick start — Windows (CMD)

Install **JDK 21** and **Apache Maven 3.9.x**. Clone or download this repository and open its root folder in VS Code. The commands below run from the **repository root** and do not depend on a particular Windows username:

```cmd
java -version
mvn -version
mvn -f library-management\pom.xml clean test
mvn -f clinic-appointments\pom.xml clean test
mvn -f event-ticketing\pom.xml clean test
```

If `mvn` is not on your PATH, use your Maven installation's `bin\mvn.cmd` with `-f`, for example `"C:\path\to\apache-maven\bin\mvn.cmd" -f library-management\pom.xml clean test`. First-time builds may download Maven/JUnit dependencies.

Run the original demos (no build required for the included JARs):

```cmd
java -jar library-management\dist\library-management-1.0.0-baseline.jar
java -jar clinic-appointments\dist\clinic-appointments-1.0.0-baseline.jar
java -jar event-ticketing\dist\event-ticketing-1.0.0-baseline.jar
```

Each application also has its own [architecture and build documentation](library-management/ARCHITECTURE.md) and separate `pom.xml` file. These are functioning, deterministic, in-memory teaching applications—not production-ready systems.

## Reproduce the frozen baseline and measurements

From Windows CMD in the repository root:

```cmd
powershell -NoProfile -ExecutionPolicy Bypass -File tools\Verify-Baseline.ps1
powershell -NoProfile -ExecutionPolicy Bypass -File tools\Validate.ps1 -PmdHome "C:\path\to\pmd-bin-7.29.0"
```

The first command verifies production-source, test-source, and Maven POM checksums against each project's `baseline/source-sha256.csv`. The second runs a new build and measurement analysis using **PMD/CPD 7.29.0**, the bundled pinned **CK** JAR, and the custom **`tools/Measure.java`** course-aligned instrument. It writes new output to `rechecks/` rather than replacing the frozen `baseline/` evidence. Supply the PMD installation directory containing `bin\pmd.bat`; `-CkJar` can optionally override the bundled CK JAR, though versions must then be compared. Windows scripts are supplied for local reproduction; the frozen analysis reports document the Linux run.

**Metric choices are deliberate:** We use **course-style CBO** (incoming ∪ outgoing dependencies among production project types), **LCOM2** (`max(P − Q, 0)` with the slide's all-empty-set exception), and **CK LOC**, keeping the same operational definitions before and after each treatment. CK's `cbo`, `lcom`, and `lcom*` columns are retained as *separate* tool measures, not silently substituted for the selected course measures. Full counting rules, exclusions, P/Q matrices, and provenance appear in [METRIC_DEFINITIONS.md](METRIC_DEFINITIONS.md).

### Baseline measurements — selected God Classes

| Class | Course CBO | P (unrelated method pairs) | Q (related pairs) | Course LCOM2 | CK LOC |
|---|---:|---:|---:|---:|---:|
| `LibraryDesk` | 23 | 297 | 138 | 159 | 202 |
| `ClinicOperations` | 27 | 534 | 132 | 402 | 227 |
| `TicketOffice` | 28 | 398 | 197 | 201 | 254 |

These are **class-level snapshots**, not whole-application metric totals. Original per-class results are available under each project's `baseline/baseline-metrics.csv` and `baseline/reports/course/`. The difference between a class-level result and a system-wide result must be kept explicit in the report.

## Repository guide

- [EXPERIMENT_READINESS.md](EXPERIMENT_READINESS.md) — subjects, proposed independent treatments, threats to validity, and technical readiness.
- [METRIC_DEFINITIONS.md](METRIC_DEFINITIONS.md) — exact CBO, LCOM2, LOC, CK, and PMD conventions; method–attribute matrix definitions.
- [COURSE_ALIGNMENT.md](COURSE_ALIGNMENT.md) — alignment with the supplied SWE 439 presentations (including the **58-slide** OO metrics deck) and written project guidelines.
- [AI_DISCLOSURE.md](AI_DISCLOSURE.md) — generation, instructor-permission account, and measurement-tool disclosure.
- `library-management/`, `clinic-appointments/`, `event-ticketing/` — source, tests, runnable JAR, project README, `SCREENING_REPORT.md`, and frozen `baseline/` analysis evidence.
- `tools/Measure.java` — custom, AI-assisted measurement program computing P, Q, LCOM2, and course-style CBO; `tools/instrument-validation/` contains verification fixtures.
- `tools/vendor/` — pinned CK artifacts and retained upstream notices; vendor licenses are distinct from any license for this repository.
- `PACKAGE_SHA256.csv` — checksums of packaged files (other than the manifest itself); each project's `baseline/source-sha256.csv` separately protects the experimental source and POM.

## GitHub and future refactoring workflow

This repository is intended to let the course team and grader examine the original applications and reproduce their measurements. After the initial source commit, create a **`baseline-v1` Git tag** to mark the untouched version. For Milestone 2, branch or copy from that tag **separately** for each God Class and Code Clone Extract Method treatment; do not combine two refactorings and attribute their effects independently. Preserve the old reports and compare measurements using the same tools and rules. The GitHub repository URL can be supplied in the Milestone 1 report after publication.

Extract Method may increase LOC, leave CBO unchanged, alter LCOM2 in either direction, or leave a God Class warning in place. All results—including no improvement—must be reported without selectively adjusting the original programs. The applications were intentionally screened for detectable smells, and their shared AI-generated origins limit generalization to naturally evolved industrial software.
