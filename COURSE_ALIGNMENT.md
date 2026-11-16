# Course-source review and alignment

The eight SWE 439 presentation decks guided the experimental design; **the revised 58-slide Object-oriented Design Metrics presentation was reviewed subsequently**, replacing the original 25-slide edition used when this package was generated. The separate written **SWE 439 (261) – Project guidelines.docx** was also consulted to confirm Milestone 1 deliverables and the allowance for students' own code. The presentation decks and guideline sheet are not redistributed in this package. The student has reported direct verbal confirmation that both LLM assistance and automated tools are acceptable; no written confirmation is bundled.

| Attached deck | Slides | Relevant guidance applied |
|---|---:|---|
| 01_Introduction to Software Quality Engineering _Niazi.pptx | 29 | Slides 10–12: quality planning, QA and measurement; 21: distinguish verification from validation. Both execution evidence and a manual suitability review are supplied. |
| 02_Chapter 01 - Measurement - what is it and why do it_students.pptx | 22 | Slides 11–15: entities/attributes and explicit measurement rules; 19–21: measurements must serve goals and establish a baseline. |
| 03_Chapter 02 - The basics of measurement_Niazi.pptx | 67 | Slides 4/9: representation condition; 25: LOC counting model; 57–66: meaningful interpretation, operations and objective measures. Tool conventions are explicit. |
| 04_Refactoring-Improving design and code quality_Niazi(1) (1).pptx | 50 | Slides 4/7: smells are design problems rather than functional bugs; 9/17–18: behavior preservation and incremental checks; 20/24–25/29: same-class Extract Method for duplicated code; 32/39: large classes commonly need class-level responsibility changes. |
| 05_Object-oriented design metrics_Niazi_v2.pptx | **58** | Slide 13: CBO as incoming/outgoing union; slides 17–19: RFC; slides 23–26: LCOM2 (including P/Q and the all-empty-field-set exception); slides 45–55: LCOM1–LCOM5 and other cohesion metrics; slide 57: additional coupling metrics; slide 9: root-at-zero DIT. Actual CK definitions are checked separately. |
| 6_Package-level metrics-I_Niazi.pptx | 12 | Distinguishes package cohesion/instability from class-level cohesion/coupling. Those package measures are not substituted for the three requested dependent variables. |
| 07_Chapter 04 - Empirical investigation_Niazi_v2.pptx | 29 | Slides 7–10/15–16: measured evidence and controlled investigation; 25: threats to validity. Generated subjects and purposive selection are disclosed. |
| 08-Chapter 04 Experiment Process_Niazi_v2.pptx | 49 | Slides 10–11/18–19: study Extract Method on God Classes/code clones using coupling, cohesion and LOC, in three Java projects with at least 25 classes; 13–14/22–33: plan variables, subjects, instrumentation and validity; 42–47: preparation, execution and data validation. |

## Explicit scope decisions

1. The experiment-process slides frame the context as **existing open-source Java projects**, while the separate written project guidelines explicitly allow **students' own code** as long as the size requirement is met. The student also reports **direct confirmation** from Dr. Niazi that generated applications and automated measurement/LLM tools are allowed. These original subjects are accurately labelled **AI-generated educational baselines**, not naturally evolved third-party open-source systems. There is no independent written record of the permission in the package.
2. The course threshold is at least 25 classes. The task's narrower target is 25–30 **regular production classes**. All three satisfy both size criteria: 26, 27 and 27, with enum/test counts separate.
3. The study technique is Extract Method. The slides do not imply that it removes an entire God Class or always improves metrics. Proposed God Class targets only separate a coherent block within the existing class. No Extract Class/Move Method treatment has been performed or bundled.
4. The written SWE 439 Project Guidelines specify Milestone 1 on **21 November 2026** and Part 1 submissions covering GQM objective, hypotheses, experimental variables, three project descriptions/URLs/class counts, metric definitions, baseline measurement Excel (`Team#-P1.xlsx`), and six detected smells. The technical evidence is available; the **formal Part 1 report and Excel file remain separate submission tasks**.
5. Runtime behavior is deterministic, local and synthetic. An executable end-to-end demo plus important JUnit business-operation tests supports validation. No commercial readiness, exhaustive testing, clinical suitability, security certification or real payment handling is claimed.

## Goal template for this subject set

Analyze the application of Extract Method to God Class and code-clone blocks for the purpose of evaluating its effect on coupling, cohesion and LOC from the perspective of SWE 439 software quality engineering students in an offline experiment using three instructor-permitted, AI-generated Java teaching applications.

This replaces the lecture example's source-population description transparently. Any conclusion should remain limited to these generated subjects and the precisely selected extractions.
