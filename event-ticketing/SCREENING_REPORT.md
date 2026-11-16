# Screening and validation: Event Ticketing System

Validated on 15 November 2026 for the original, pre-refactoring version. This is an AI-generated teaching subject created with instructor permission reported by the student. It is not claimed to be a naturally evolved open-source application. No Extract Method treatment has been performed.

## Screening decision

**Technically suitable for Milestone 1 and for a subsequent controlled Milestone 2 treatment.** Source, behavior checks, detector findings and metric files are present. Administrative acceptance remains subject to the instructor's AI-subject permission and any milestone rubric not attached here. The attached experiment slides refer to three existing open-source projects with at least 25 classes; the explicitly authorized generated-subject substitution must remain disclosed.

## Executed checks

| Requirement/check | Observed result |
|---|---|
| Java/Maven | Temurin JDK 21.0.9+10, Maven 3.9.9; compiler release 21 |
| Production regular classes | 27; all top-level concrete classes, including entry point |
| Other production declarations | 2 enums; 0 interfaces, 0 annotations, 0 records, 0 anonymous or nested classes |
| Test classes | 1 separate JUnit class; excluded from production metrics |
| Automated tests | 15 executed; 0 failures, 0 errors, 0 skipped |
| Compilation/package | `mvn -B -o clean verify` exited 0 after dependency provisioning |
| Java target verification | Every production class file has major version 65 (Java 21) |
| Executable demonstration | Packaged JAR exited 0; actual output in `baseline/reports/demo.log` |
| PMD GodClass | 1 finding(s), no reported processing/configuration errors |
| CPD at 40 tokens | 1 duplicate group(s); raw report retained without suppression |
| CK | 29 type rows; 27 regular-class rows; no missing production types |
| Course instrument | AST-based inventory, direct method/field matrix and course-style metrics generated |
| Original source | `baseline/source-sha256.csv` freezes production source, JUnit source and POM |

Tests ran on Linux, using a full Java 21 JDK. The CMD/PowerShell reproduction instructions are supplied but have not been executed on Windows in this environment. Maven/JUnit and analysis commands are actual execution records, not proposed results. Raw commands, exit codes and UTC timestamp: `baseline/reports/verification.json`.

## God Class: detector and manual review

File: `src/main/java/swe439/events/TicketOffice.java`, class declaration line **7**.

PMD's exact message: **Possible God Class (WMC=130, ATFD=91, TCC=33.109%)**.

The default PMD 7.29.0 rule requires WMC ≥ 47, ATFD > 5 and TCC < 1/3 simultaneously. No threshold changes or rule suppressions were used. PMD identifies the class declaration; that line is not the whole problematic method or responsibility range.

The box office combines event announcements/scheduling, attendee administration, promotion management, hold inventory, checkout and ticket issuance, refunds, admission, receipts and reporting. Capacity pools and the journal are distinct subsystems yet the facade owns their orchestration and pricing decisions.

This is more than a labelled facade: its policy checks, calculations, state transitions and reporting logic make it complex, foreign-data dependent and responsible for independent changes. Some coordination is legitimate; the manual diagnosis concerns the amount of decision logic accumulated in the coordinator.

**Proposed future Extract Method opportunity (not applied):** in `checkout, lines 259–288`, introduce a private `allocateTickets(String orderId, Reservation reservation, List<OrderLine> lines, PricingBreakdown pricing)` for that coherent policy/issuance block, preserving control flow, exception behavior and state mutation order. Inspect the exact contiguous selection in the source before applying the treatment. This target is separate from the selected clone's pricing/fine block.

Extract Method retains the same class and responsibilities. It may improve local readability while leaving the God Class warning, CBO or cohesion unchanged, or making some metrics worse. It is not a substitute for the Extract Class/Move Method techniques discussed for large classes in refactoring slides 32/39. Only the assigned Extract Method treatment should be used in Milestone 2.

## Code Clone: detector and manual review

CPD threshold: **40 Java tokens**, default identifier/literal handling; no ignore-identifier/literal or suppression flags. Selected match: **174 duplicated tokens**, 20 lines per CPD occurrence.

Locations: `src/main/java/swe439/events/TicketOffice.java:194–213`; `src/main/java/swe439/events/TicketOffice.java:236–255`.

Affected operations: `quoteBasket` and `checkout`, in the same class. CPD may include a method boundary or surrounding context in a reported span; the future extraction should select the repeated business block rather than blindly copying the full token span.

Basket quotes and reservation checkout both total price-band amounts/fees and validate/apply capped percentage promotions. The repeated block changes the exact amount customers pay. Tests check that quotes, paid orders and per-ticket price allocations reconcile, including uneven prices and discounts.

The selected finding is executable business logic, not repeated comments, generated GUI code, trivial accessors or a documentation example. Other matches, if any, are preserved in the raw report rather than hidden; they need not all be experimental targets.

**Proposed future target (not applied):** private `calculatePricing(String performanceId, List<ReservationItem> items, String promoCode, LocalDateTime now)`; replace the two repeated calculation blocks with calls while retaining surrounding validation, posting and lifecycle mutations. Maintain current integer arithmetic, rounding, caps and exception behavior.

## Baseline metrics for the detected class

| Metric family | Metric | Observed value |
|---|---|---:|
| CK | `cbo` | 26 |
| CK | `cboModified` | 28 |
| CK | `lcom` | 201 |
| CK | `lcom*` | 0.8 |
| CK | `loc` | 254 |
| CK | `wmc` | 103 |
| CK | `rfc` | 135 |
| CK | `tcc` | 0.34402853 |
| Course instrument | Declared instance methods (constructors/static excluded) | 35 |
| Course instrument | P / Q | 398 / 197 |
| Course instrument | LCOM2 with all-empty-set special case | 201 |
| Course-style coupling | Symmetric union over production declared types | 28 |

CK regular-class LOC sum is **1003**; all production types together have **1005** CK LOC. Literal physical file lines over production `.java` files, including imports/comments/blanks, total **1535**. These are distinct measures and must not be mixed in before/after calculations. Means/totals alone can hide changes in the treated class; preserve class-level rows and report both target and project summaries.

The selected class's CK `lcom` and course LCOM2 happen to match here. This does not establish equivalence for every class: CK includes different declarations and omits the course all-empty special case. CK TCC/WMC and PMD TCC/WMC also use different counting rules. See root `METRIC_DEFINITIONS.md` and the included implementation sources.

## Executed behavioral checks

- `admissionRejectsDuplicateRefundedAndWrongPerformance`
- `basketMergesItemsAndReservationSnapshotsStayStable`
- `cancellationReleasesHoldsAndRefundsFullPaidAmount`
- `expiryIsInclusiveAndCleanupIdempotent`
- `freeTicketsAndFullDiscountDoNotProduceNegativeRefunds`
- `holdsAndOrdersConserveInventory`
- `multiPoolFailureDoesNotPartiallyReserve`
- `onlyOwnerMayReleaseOrCheckout`
- `partialRefundBoundaryAndClosedWindow`
- `paymentMismatchAndDuplicateReferenceKeepHoldIntact`
- `pricingClonePathsAndDiscountAllocationAgree`
- `promotionsCapacityAndPriceFreezeAreValidated`
- `refundsUseDiscountedBaseAndReleaseExactlyOneTicket`
- `reportsReceiptsAndManifestTrackRefunds`
- `restrictionsAndBlockedAttendeesAreEnforced`

Tests assert public outputs, balances, ownership, boundary behavior and failure-state preservation. They are a regression foundation for the proposed treatment, not a claim of exhaustive path coverage. No coverage percentage has been invented.

## Evidence and preservation

- `baseline/reports/pmd-godclass.xml`: original PMD XML and actual WMC/ATFD/TCC message.
- `baseline/reports/cpd-40.xml`: original CPD XML, token counts, line spans and duplicated source fragments.
- `baseline/reports/ck/`: original class, method, variable and field CSVs from the pinned CK build.
- `baseline/reports/course/`: AST declaration inventory, direct field-access matrix and independently defined course metrics.
- `baseline/reports/junit/`: original Surefire XML/text, with test counts and individual cases.
- `baseline/reports/*log` and `verification.json`: actual build/demo/analysis logs, commands and return codes.
- `baseline/baseline-metrics.csv`: portable class/type-level metric join; original raw CSV files remain unchanged.
- `dist/event-ticketing-1.0.0-baseline.jar`: the tested original executable.

The report paths inside raw tool output may contain the Linux workspace path. Map the suffix beginning with `src/main/java/` to this project's directory on Windows; portable inventory/metric files already use relative paths. No raw paths or findings were rewritten to imply Windows execution.

## Experimental limits

This subject was generated to meet explicit domain, size and smell-screening criteria. Selection was therefore purposive and detector-conditioned, not random sampling of naturally evolved software. Shared author/model, common toolchain, small size, in-memory operation and common coordinator-style God Classes limit independence and generalization. Domain models/algorithms differ, but these are not independent industrial evolution histories.

The design was screened for the required baseline smells, not optimized against a measured future outcome. No before/after outcome is known or guaranteed. Preserve unchanged and adverse metric results as valid observations. Record any later bug fix separately before a treatment; do not combine a behavior change with the refactoring comparison.
