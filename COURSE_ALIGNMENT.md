# Course-source review and alignment

All eight attached SWE 439 presentation files were inspected before implementation. Slide text, including embedded mathematical text relevant to LCOM2, was extracted from their original PPTX content. This package does not redistribute the instructor's slide decks. No standalone project assignment sheet, milestone rubric or independent permission message was among the attached project sources.

| Attached deck | Slides | Relevant guidance applied |
|---|---:|---|
| 01_Introduction to Software Quality Engineering _Niazi.pptx | 29 | Slides 10–12: quality planning, QA and measurement; 21: distinguish verification from validation. Both execution evidence and a manual suitability review are supplied. |
| 02_Chapter 01 - Measurement - what is it and why do it_students.pptx | 22 | Slides 11–15: entities/attributes and explicit measurement rules; 19–21: measurements must serve goals and establish a baseline. |
| 03_Chapter 02 - The basics of measurement_Niazi.pptx | 67 | Slides 4/9: representation condition; 25: LOC counting model; 57–66: meaningful interpretation, operations and objective measures. Tool conventions are explicit. |
| 04_Refactoring-Improving design and code quality_Niazi(1) (1).pptx | 50 | Slides 4/7: smells are design problems rather than functional bugs; 9/17–18: behavior preservation and incremental checks; 20/24–25/29: same-class Extract Method for duplicated code; 32/39: large classes commonly need class-level responsibility changes. |
| 05_Object-oriented design metrics_Niazi_v2.pptx | 25 | Slide 11: CBO is an incoming/outgoing union; 15–17: RFC union; 21–24: LCOM2 P/Q formula and all-empty-field-set exception; 7: root-at-zero DIT convention. Actual CK definitions are checked separately. |
| 6_Package-level metrics-I_Niazi.pptx | 12 | Distinguishes package cohesion/instability from class-level cohesion/coupling. Those package measures are not substituted for the three requested dependent variables. |
| 07_Chapter 04 - Empirical investigation_Niazi_v2.pptx | 29 | Slides 7–10/15–16: measured evidence and controlled investigation; 25: threats to validity. Generated subjects and purposive selection are disclosed. |
| 08-Chapter 04 Experiment Process_Niazi_v2.pptx | 49 | Slides 10–11/18–19: study Extract Method on God Classes/code clones using coupling, cohesion and LOC, in three Java projects with at least 25 classes; 13–14/22–33: plan variables, subjects, instrumentation and validity; 42–47: preparation, execution and data validation. |

## Explicit scope decisions

1. The experiment-process slides describe **existing open-source Java projects**. The user's task explicitly reports Dr. Niazi's permission to generate applications for this assignment. These subjects use that authorized substitution and are labelled **AI-generated educational baselines**, not presented as naturally evolved industrial open-source systems. The permission is recorded as the student's report; no independent evidence of it is fabricated.
2. The course threshold is at least 25 classes. The task's narrower target is 25–30 **regular production classes**. All three satisfy both size criteria: 26, 27 and 27, with enum/test counts separate.
3. The study technique is Extract Method. The slides do not imply that it removes an entire God Class or always improves metrics. Proposed God Class targets only separate a coherent block within the existing class. No Extract Class/Move Method treatment has been performed or bundled.
4. User-supplied milestone timing is Milestone 1 on **21 November 2026**. No additional milestone-specific document requirements are invented from the generic lecture examples. Readiness here means the technical subjects and evidence are available; formal submission formatting remains the student's rubric-dependent step.
5. Runtime behavior is deterministic, local and synthetic. An executable end-to-end demo plus important JUnit business-operation tests supports validation. No commercial readiness, exhaustive testing, clinical suitability, security certification or real payment handling is claimed.

## Goal template for this subject set

Analyze the application of Extract Method to God Class and code-clone blocks for the purpose of evaluating its effect on coupling, cohesion and LOC from the perspective of SWE 439 software quality engineering students in an offline experiment using three instructor-permitted, AI-generated Java teaching applications.

This replaces the lecture example's source-population description transparently. Any conclusion should remain limited to these generated subjects and the precisely selected extractions.
