# Experimental readiness assessment

**All three applications are technically ready as Milestone 1 baselines and as inputs to a future Milestone 2 Extract Method experiment.** None contains the proposed experimental refactorings. Tests, original detector reports, class metrics, executable JARs, source hashes and Windows reproduction instructions are included.

The written project guidelines set Milestone 1 for **21 November 2026**, permit students to use their own code when it meets the minimum class size, and require a separate Part 1 research-design submission and `Team#-P1.xlsx` baseline measurements file. The student reports direct confirmation that LLMs and automated tools are allowed. Generated-subject origin and tool use must still be disclosed; these technical baselines do **not** replace the formal submission.

## Requirement-by-requirement comparison

| Requirement | Library management | Clinic appointments | Event ticketing |
|---|---|---|---|
| Complete, independent Maven project | Yes | Yes | Yes |
| Java 21 compiler release / bytecode 65 | Verified | Verified | Verified |
| Regular production classes (target 25–30) | 26 | 27 | 27 |
| Production enums | 0 | 2 | 2 |
| Production interfaces / records / anonymous / nested classes | 0 / 0 / 0 / 0 | 0 / 0 / 0 / 0 | 0 / 0 / 0 / 0 |
| Separate JUnit test classes | 1 | 1 | 1 |
| JUnit tests executed and passed | 11 / 11 | 13 / 13 | 15 / 15 |
| Test failures / errors / skipped | 0 / 0 / 0 | 0 / 0 / 0 | 0 / 0 / 0 |
| `mvn clean verify` and executable demo | Passed | Passed | Passed |
| PMD 7.29.0 GodClass | LibraryDesk | ClinicOperations | TicketOffice |
| PMD WMC / ATFD / TCC | 109 / 67 / 31.724% | 109 / 92 / 19.820% | 130 / 91 / 33.109% |
| Selected CPD match at 40-token threshold | 131 tokens | 104 tokens | 174 tokens |
| Selected duplicate domain logic | Penalty preview/return | Quote/invoice allocation | Quote/checkout pricing |
| Manual meaningfulness review | Documented | Documented | Documented |
| Future same-class Extract Method candidates | Documented, not applied | Documented, not applied | Documented, not applied |
| Raw CK class/method/field/variable metrics | Saved | Saved | Saved |
| Independent course-style metrics/matrix | Saved | Saved | Saved |
| Immutable baseline source manifest | Saved | Saved | Saved |
| External runtime dependencies | None beyond Java 21 | None beyond Java 21 | None beyond Java 21 |
| Milestone 1 technical readiness | Ready | Ready | Ready |
| Milestone 2 technical input readiness | Ready | Ready | Ready |

Detector rules were not suppressed or retuned. All original CPD groups are retained, including any unselected boilerplate matches. Only the reviewed executable business blocks are proposed as treatment targets. Exact locations are in the per-project screening reports; after changing source, old line numbers no longer identify the same spans reliably, so preserve baseline hashes.

## Why these are distinct subjects

The library application uses physical-copy inventory, dated loans, title FIFO queues, per-member eligibility and fine/acquisition ledgers. The clinic application uses interval conflict detection across three calendars, availability/leave, appointment/encounter state transitions and invoice snapshots. The ticketing application uses expiring capacity holds, atomic multi-pool allocation, capped promotions, per-ticket discount distribution, journal records and admission/refund states.

They share Java/Maven/JUnit and the required overloaded coordinator smell. They do not share a generic domain engine or contain renamed copies of one business implementation. Their common AI author and shared coordinator pattern are nevertheless limits on experimental independence.

## Milestone 1 package use

1. Retain the original ZIP and extracted source, and run `tools/Verify-Baseline.ps1` from CMD to check source/test/POM hashes.
2. Use each `SCREENING_REPORT.md` to document the detected God Class, exact PMD measurements, clone token count and future method target. Attach original XML/CSV evidence rather than a hand-entered claim alone.
3. Use the root metric definitions to state whether the dependent variables are CK `cbo`, CK `lcom`, course LCOM2, course-style CBO or CK LOC. A label such as “LCOM” without its convention is insufficient.
4. Declare that the subjects were AI-generated with instructor permission and purposively screened. Cite the actual attached slide references and tool versions. Do not claim an industrial repository history or a favorable future result.

The original reports already establish the technical baseline. Re-running the Windows script is useful for local verification and a Windows execution record, but it writes a separate result directory rather than replacing the preserved evidence. Windows scripts were not executed in the Linux validation environment.

## Milestone 2 design to prepare later

The selected clone and the God Class are in the same coordinator class in each subject. Treating both sequentially in one branch would confound the effects of the two selections. A clearer design is:

| Variant per project | Starting point | Permitted treatment | Purpose |
|---|---|---|---|
| Original | Preserved package | None | Shared control |
| God-Class-block variant | Fresh original copy | Extract the separate responsibility/policy/issuance block named in the screening report | Measure that specific extraction in a God Class |
| Clone-block variant | Fresh original copy | Extract the repeated calculation block and replace both occurrences | Measure that specific clone extraction |

This yields six future treatment copies plus the three originals. **Those copies/refactorings have not been created here.** If the course explicitly requires a combined treatment, document its order and report its joint effect; do not interpret the combined difference as two independently identified effects.

For each treatment, record the exact contiguous block, helper signature, call replacements and rationale **before examining after-metrics**. Compile and run the unchanged regression suite after the extraction, compare deterministic demo output, inspect the diff for behavioral edits, then rerun the same tools over the same production scope. Retain both source versions and every outcome, including unchanged or adverse results. Do not add features, fix an unrelated bug, change arithmetic, move methods/classes or redesign public APIs as part of the treatment.

Extract Method can increase method count or WMC, leave CBO unchanged, alter direct-field cohesion without altering responsibilities and leave GodClass detection in place. Removing duplicated code can reduce source size while adding call/helper overhead. None of those directions is a guaranteed improvement. A non-directional research question asks how each defined measurement changes; a per-metric null can be “no change,” with descriptive differences reported honestly. With three generated projects, treat statistical significance and generalization claims cautiously.

## Threats to validity and controls

| Validity dimension | Threat in this subject set | Control or explicit limitation |
|---|---|---|
| Construct | CK labels differ from course CBO, RFC and LCOM2; LOC depends on counting model. | Include pinned source implementations, explicit conventions, raw columns and the executed all-empty-field fixture; do not rename metrics by assumption. |
| Construct | God Class rule thresholds are proxies for responsibility problems. | Pair PMD findings with a manual responsibility review. Some facade coordination is legitimate. |
| Internal | Mixed refactorings, bug fixes, formatting or sequential clone/God changes could drive the observed difference. | Frozen originals/hashes, separate treatment copies, same tests/toolchain/scope and focused diffs. |
| Internal | Both selected smells occur within one class. | Use separate branches/copies for the two target kinds; avoid attributing a combined effect twice. |
| External | AI generation, detector-conditioned selection, small local teaching scope and common author differ from naturally evolved software. | Disclose generation/permission and purposive sampling; restrict conclusions to these subjects. Domain differences do not create independent development histories. |
| Conclusion | Three projects and several correlated class/method metrics can create weak or inflated statistical claims. | Report project/target-level descriptive before/after values and exact changes; do not treat each generated method as an independent project or search selectively for positive metrics. |
| Instrumentation | A different CK SNAPSHOT, Java runtime, field-collection option or parser scope can change results. | Bundle exact CK tool/checksum; retain versions and `false 0 true` options; use PMD/CPD 7.29.0 and Java 21 consistently. |
| Behavior | Tests cover selected operations, not every possible client mutation, path or race. | Retain regression tests, manual diff/output checks and scope statement. No exhaustive coverage or concurrency guarantees are claimed. |

## Known application boundaries

These are in-memory, single-threaded teaching applications with deterministic supplied dates/times and trusted in-process callers. They have no authentication, databases, network services, scheduler, durable transaction recovery or concurrency control. The clinic's insurance and goodwill-refund rules are deliberately simplified and documented. Ticketing is section-capacity admission, not numbered seats, and hold cleanup is explicit. These are defined scope boundaries rather than commercial-product claims.

There is no remaining failed application validation or unavailable requested analyzer. What remains for Milestone 1 is the student's formal submission/report assembly under the actual rubric. What remains for Milestone 2 is the **future** approved Extract Method treatment and after-measurements; performing it now would destroy the requested separation.
