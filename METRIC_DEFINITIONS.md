# Measurement definitions and provenance

The instrument, scope and counting convention are part of each measurement. Identical labels do not establish identical metrics. This package preserves raw tool outputs and supplies a separately named course instrument rather than renaming CK columns to match the lectures.

## Fixed measurement scope

Production input is each project's `src/main/java` only. Tests, Maven `target`, executable `dist` files, reports, fixtures and `tools` are excluded. Class counts include concrete top-level production classes and the executable entry point. Enums are reported separately; interfaces, annotation types, records, anonymous and nested classes are zero in these applications. JUnit classes are counted separately from compiled test output.

CK emits rows for enums as well as classes. Use `type=class` for the regular-class sample, keeping the enum rows available for audit. There are no inner-class LOC double-counting issues in these subjects. The course instrument emits an inventory and metric rows for all production declared types; analysis summaries identify the treated regular class explicitly.

## Coupling

| Measure | Actual operational definition | Relation to SWE 439 |
|---|---|---|
| CK `cbo` | `CBO.java` accumulates distinct referenced/resolved type names from declarations, instantiation, calls, returns, casts, annotations and similar AST uses. Resolved `java.*`, `javax.*` and primitive types are excluded. It cleans duplicate simple/qualified spellings. | Primarily outgoing type dependencies, not the course's symmetric incoming/outgoing union. The implementation does not explicitly remove the current class from its set, so some self-typed constructs can also contribute. |
| CK `cboModified` | `CKClassResult.getCboModified()` uses `CouplingExtras.getValueCBOClass()`: incoming set size **plus** outgoing set size, gathered by `Coupling.java`. | A sum is not a union: a class related in both directions can be counted twice. Do not substitute this column for slide 13's CBO. |
| Course-style CBO in `Measure.java` | Resolve source identifiers/member references using the JDK compiler. Gather declared-type dependencies from fields, locals, signatures, inheritance, calls and type references. Retain only production declared types; remove self; find reverse edges; count `outgoing ∪ incoming`. The universe includes project enums but excludes JDK/test/tool types. | Implements slide 13's symmetric-union principle under an explicitly bounded project-type scope. It is an operationalization, not a claim that the slides specify every parser or library-inclusion detail. |

`course-metrics.csv` contains outgoing/incoming sets so the union can be inspected. A bidirectional relationship counts once in this course-style number. Keep the universe and scope unchanged before/after. The fixed-class fixture demonstrates that `Neighbor → Mixed` gives each class CBO 1. An import alone is not a dependency in the course instrument; actual class-tree type references are resolved. It is static analysis, not runtime tracing or whole-program reflection analysis.

## Cohesion: course LCOM2 versus CK

The attached **05_Object-oriented design metrics_Niazi_v2.pptx**, slides 23–26, defines instance-field sets `I_i` for methods. For unordered method pairs:

- P: pairs whose field-set intersection is empty.
- Q: pairs whose intersection is nonempty.
- LCOM2: `max(|P| − |Q|, 0)`.
- **Slide 23 additionally says that if every field set is empty, P is empty.** Therefore that special case yields LCOM2 0, rather than the number of method pairs.

The `Measure.java` course convention uses declared instance methods of every visibility, excluding constructors, static methods and inherited methods. It counts direct reads/writes of fields declared by the measured class, resolves actual field symbols, and excludes static fields. It does not propagate a helper's field accesses into its caller. Empty methods paired with nonempty methods still contribute unrelated pairs; the all-empty exception applies only when every set is empty. Fewer than two considered methods yields zero. The slides do not specify all constructor/static/transitive details, so these choices are recorded here and must remain fixed for treatment measurements.

The exported `method-field-matrix.csv` makes each field set auditable. `P_unrelated` is P **after** the course all-empty exception; `all_field_sets_empty` records whether it was applied.

### CK `lcom`

At pinned commit `8a1ef916d597d33ad619d748b616bb7dbc3f0c36`, `LCOM.java` does use the same **pair-difference algebra**: add one for an empty intersection, subtract one for a shared-field intersection, then clamp at zero. However:

1. It collects source `MethodDeclaration` nodes, including explicit constructors and static methods.
2. Its declared-field-name collection includes static fields; it does not implement the course's instance-only convention.
3. It matches `SimpleName` text to declared field names, rather than requiring an exact resolved instance-field binding. Shadowed names can therefore affect the result.
4. It **does not implement slide 23's all-empty-field-set exception**.

The executed fixture in `tools/instrument-fixture` is a concrete distinction: `Empty` has two methods touching no instance fields; course LCOM2 is **0**, while the actual CK `lcom` output is **1**. The checks and both outputs are retained in `tools/instrument-validation`. The three detected God Classes happen to have equal CK `lcom` and course LCOM2 values in this baseline, because their considered declarations/field sets coincide sufficiently here. That is an observation, not a general equivalence.

### CK `lcom*`

The pinned `LCOMNormalized.java` computes:

`lcom* = (1/a) × Σ[(m − μ(A_i))/m]`

where `a` is the number of declared fields, `m` is the collected method count and `μ(A_i)` is the number of collected methods using field `A_i`. Its code returns 0 when there are no declared attributes. Name-based collection and declaration choices are those of that implementation. This is a normalized field-usage measure. It is **not** the course's P/Q LCOM2, and it should not be silently substituted for a differently normalized Henderson-Sellers formula with an `m−1` denominator. The upstream comments and executed implementation are included together.

### TCC

PMD's TCC counts directly field-connected pairs among declared methods, divided by the number of possible pairs. The 7.29.0 implementation in `JavaMetrics.java` includes method declarations without a visibility filter, excludes constructors by node kind, and does not propagate helper call-tree field usage.

CK's `TightClassCohesion.java` uses its visible (nonprivate) method collection and direct plus locally reachable field accesses, with different constructor/declaration behavior. **Pass `true` for CK's variable/field option**, as in every frozen run here; turning it off can produce misleading zero TCC/LCC values. CK TCC is not interchangeable with the PMD TCC used by GodClass. For example, TicketOffice has PMD TCC **33.109%** and CK TCC **0.34402853**; the difference does not invalidate the PMD finding.

## Lines of code

| Measure | Counting rule |
|---|---|
| CK `loc` | `CKVisitor` calls `LOCCalculator.calculate(node.toString())`: nonblank, noncomment lines in Eclipse JDT's serialized type AST. It counts brace/code lines, can put multiple source statements on one serialized line and excludes package/import declarations outside the type. This is not a literal file line count. |
| Physical source lines in screening reports | Python `len(text.splitlines())`, summed over production `.java` files. Includes package/import lines, comments, braces and blank lines. This is a secondary file-size count, not relabelled CK SLOC. |
| Course principle | Basics of Measurement slide 25 requires explicit LOC rules, including scope, comments, declarations, multiple statements and platform handling. It does not mandate a single LOC implementation. |

All applications were consistently formatted with Google Java Format 1.24.0 **before** final baseline measurement. No extraction or behavioral change was performed by formatting. Preserve the selected counting model. Do not mix file lines with CK LOC, include tests only after treatment, or change formatter policy between versions. Class-level CK LOC is the primary stored size measure for the proposed comparisons.

## Other raw CK metrics

They are preserved for audit, not silently used as the course definitions:

- CK `wmc`: the pinned AST visitor adds method/initializer and branch-expression contributions, including its specific boolean-expression handling. PMD WMC uses PMD's CYCLO sum; it includes contributions such as throw statements that need not match CK. In the God Classes the recorded WMC values differ, so report the tool name with the number. The course's unity-weight WMC would merely count methods and is another convention.
- CK `rfc`: `RFC.java` counts the set of unique invoked method identifiers, not the union of declared methods and invoked methods specified in course slides 15–17. Overload/binding approximations apply.
- CK `dit`: upstream counts `java.lang.Object` in the hierarchy, so a direct Object subclass commonly has DIT 1; the course examples start a root at 0. NOC is a separate count of immediate subclasses.

## Detector definitions

**PMD 7.29.0 GodClass**, unmodified rule:

`WMC >= 47 && ATFD > 5 && TCC < 1.0/3.0`

WMC is PMD's sum of method/constructor cyclomatic contributions. ATFD counts foreign field usages and recognized accessor-call usages, not simply the number of distinct foreign classes. Repeated usages can contribute repeatedly. TCC is PMD's field-connected method-pair proportion. No custom threshold or suppression is configured. A finding supports screening; manual responsibility analysis is still necessary.

**CPD 7.29.0**, Java, `--minimum-tokens 40`, default identifier/literal treatment. The scans do not enable `--ignore-identifiers`, `--ignore-literals` or other normalization flags. Token matches ignore formatting/comments through tokenization; report token length and each occurrence's line span. Token duplication alone does not establish maintainability harm, so each selected block was inspected for executable domain logic and a feasible same-class method extraction.

## Reproducibility and provenance

- JDK runtime/compiler: Temurin **21.0.9+10**. Application compiler release: **21**; verified class-file major version **65**.
- Maven **3.9.9**; compiler plugin **3.13.0**, Surefire **3.5.2**, JAR plugin **3.4.2**.
- JUnit Jupiter **5.11.4**.
- PMD/CPD **7.29.0**, PMD build commit **47b3135b2cdd4afa0b4447da91786497b58bc10b**.
- CK **0.7.1-SNAPSHOT**, source commit **8a1ef916d597d33ad619d748b616bb7dbc3f0c36**, command options `false 0 true`. The exact tool JAR, sources, POM and checksums are bundled; the word SNAPSHOT alone is insufficient for version equivalence.
- Measurement-tool source: `tools/Measure.java`; no third-party parser dependency. Fixture assertions were executed, not only described.

Exact final commands, working project paths and exit codes are in each `baseline/reports/verification.json`. Each PMD/CPD raw XML retains its own version and timestamp. CK CSVs remain unedited; `baseline/baseline-metrics.csv` is a separate portable join. The original Surefire XML records individual tests. The full upstream CK test suite was not run; that is distinct from the **39 application tests**, all of which were executed and passed.

## Primary implementation references

- [Pinned CK source](https://github.com/mauricioaniche/ck/tree/8a1ef916d597d33ad619d748b616bb7dbc3f0c36), with relevant Java implementation files and source JAR also included under `tools/`.
- [PMD 7.29.0 GodClass rule source](https://github.com/pmd/pmd/blob/pmd_releases/7.29.0/pmd-java/src/main/java/net/sourceforge/pmd/lang/java/rule/design/GodClassRule.java).
- [PMD 7.29.0 metric implementations](https://github.com/pmd/pmd/blob/pmd_releases/7.29.0/pmd-java/src/main/java/net/sourceforge/pmd/lang/java/metrics/JavaMetrics.java).
- [PMD 7.29.0 documentation](https://docs.pmd-code.org/pmd-doc-7.29.0/index.html).

The attached lecture decks are the authority for course terminology; included source files are the authority for the actual tool calculations. Observed differences are documented rather than hidden or converted by assumption.
