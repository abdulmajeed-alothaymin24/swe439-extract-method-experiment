# SWE 439 experimental Java baselines

Three complete, independent Java 21/Maven teaching applications, frozen before any experimental Extract Method refactoring. **AI-generated with instructor permission as reported by the student.** Validation completed 15 November 2026; immediate target: Milestone 1 on **21 November 2026** (deadline supplied in the request).

## Verified comparison

| Project | Regular production classes | Enums | JUnit tests passed | PMD 7.29.0 God Class | Selected CPD clone tokens (minimum 40) | CK saved | Runnable JAR |
|---|---:|---:|---:|---|---:|---|---|
| Library Management System | 26 | 0 | 11/11 | `LibraryDesk` | 131 | Yes | Yes |
| Clinic Appointment System | 27 | 2 | 13/13 | `ClinicOperations` | 104 | Yes | Yes |
| Event Ticketing System | 27 | 2 | 15/15 | `TicketOffice` | 174 | Yes | Yes |

Every application has zero production interfaces, records, anonymous or nested classes and one separate JUnit test class. All **39** executed tests passed with zero failures/errors/skips. Every production class file targets Java 21 (major version 65). Detection used default GodClass thresholds and unmodified CPD token settings; all original findings are retained.

## Start on your Windows machine

Extract the package into its own directory under `C:\Users\Abdul\SWE439`. Open the resulting `SWE439_Experimental_Baselines` folder in VS Code. Each child project contains its own `pom.xml` and can be imported and built separately; there is no shared application module or external datastore.

From CMD in the extracted package root, run the verified demos immediately:

```cmd
java -jar library-management\dist\library-management-1.0.0-baseline.jar
java -jar clinic-appointments\dist\clinic-appointments-1.0.0-baseline.jar
java -jar event-ticketing\dist\event-ticketing-1.0.0-baseline.jar
```

Build and test a project:

```cmd
cd library-management
mvn clean verify
java -jar target\library-management-1.0.0-baseline.jar
```

Repeat from the other project directories. A full JDK 21 and Maven are required to build; first-time builds download the pinned JUnit/build-plugin dependencies. The supplied demos need only Java 21, with no network connection. These are executable in-memory command-line applications plus public Java business APIs, not GUI mockups.

## Verify and reproduce the analysis

From CMD in the package root:

```cmd
powershell -NoProfile -ExecutionPolicy Bypass -File tools\Verify-Baseline.ps1
powershell -NoProfile -ExecutionPolicy Bypass -File tools\Validate.ps1 -PmdHome "C:\path\to\pmd-bin-7.29.0"
```

Replace only the example PMD directory with your actual installation. Use the distribution directory containing `bin\pmd.bat`, not the `bin` folder itself. The validator builds/tests/runs all projects, invokes PMD/CPD, collects CK and course metrics, checks findings/class counts and writes **new** results under `rechecks\<timestamp>`. Original `baseline/` results are preserved. It uses the bundled pinned CK JAR; optionally pass `-CkJar "C:\path\to\your-ck.jar"` and compare its hash/version before interpreting results. A different `0.7.1-SNAPSHOT` may implement different measurements.

The scripts are supplied for Windows reproduction and were reviewed but not run on Windows here. Actual validation was executed on Linux using Temurin 21.0.9+10, Maven 3.9.9, PMD/CPD 7.29.0 and the pinned CK revision. Exact executed arguments, statuses and tool output are preserved. Full tool versions and checksums are under `tools/`.

## What to read

- [EXPERIMENT_READINESS.md](EXPERIMENT_READINESS.md): requirements matrix, milestone assessment, treatment boundaries and threats to validity.
- [METRIC_DEFINITIONS.md](METRIC_DEFINITIONS.md): actual CK definitions versus course conventions, including the all-empty LCOM2 exception.
- [COURSE_ALIGNMENT.md](COURSE_ALIGNMENT.md): all eight attached decks inspected, relevant slide references and the generated-subject substitution.
- Each project's `README.md`, `ARCHITECTURE.md`, `SCREENING_REPORT.md`, `src/`, `dist/` and immutable `baseline/`.
- `tools/Measure.java`: auditable JDK-AST class counter and course-style metric instrument, plus its executed validation fixture.
- `tools/vendor/`: the exact CK tool/sources JARs, optional formatter, upstream notices and provenance. These are not application runtime dependencies.

## Baseline metric snapshot for the detected classes

| Project/class | CK cbo | CK lcom | CK lcom* | CK LOC | Course LCOM2 | Course-style CBO union |
|---|---:|---:|---:|---:|---:|---:|
| Library Management System / `LibraryDesk` | 22 | 159 | 0.8041667 | 202 | 159 | 23 |
| Clinic Appointment System / `ClinicOperations` | 26 | 402 | 0.8498498 | 227 | 402 | 27 |
| Event Ticketing System / `TicketOffice` | 26 | 201 | 0.8 | 254 | 201 | 28 |

The course-style CBO universe here is production declared types including enums, excluding JDK, test and tool types. It follows the course's symmetric union principle but uses an explicitly bounded operational scope. It is not CK `cbo`, nor automatically CK `cboModified`. CK `lcom*` is not course LCOM2. Read the definitions before using numbers in a milestone report.

## Preserve the experiment

Keep this extracted original directory intact. Make separate working copies for future God-Class-target and clone-target treatments; do not modify the original. Hash verification detects changes to production source, tests or POM. Git users can initialize and tag the unmodified source locally, while retaining this archive as the preserved copy. Rebuilt JAR bytes may differ because of ZIP timestamps; source hashes, behavior and defined metrics are the primary reproducibility checks.

Do not assume favorable results. Extract Method can leave coupling/cohesion unchanged, increase LOC/method counts or leave a God Class warning in place. Those are valid experimental outcomes. No refactored version, expected improvement percentage or invented before/after result is included.
