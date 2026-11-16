# AI assistance and experimental-subject disclosure

The three Java applications, their accompanying tests, technical documentation, and portions of their static-analysis and validation workflow were generated with OpenAI ChatGPT/Work or associated coding capabilities for a SWE 439 Software Quality Engineering experiment.

**Instructor permission:** The student reports directly confirming with Dr. Niazi that AI assistance and automated code-analysis/measurement tools are allowed, and that the exercise does not require laborious manual measurement. The student also reports permission to generate experimental applications because the purpose is to study software quality and refactoring. This records the student's stated confirmation; no separate written permission artifact is included in this repository.

**Nature of the subjects:** These are purpose-built, AI-generated educational applications—not naturally evolved third-party open-source repositories. The written SWE 439 project guidelines explicitly allow students' own code when the minimum class-count criterion is met. All three subjects were screened against the required size, God Class, and Code Clone criteria. Their intentionally observable smells and shared generation process are limitations of the study's external validity. They were **not** optimized to produce a particular post-refactoring metric outcome.

**Tool disclosure:** Java 21, Maven/JUnit, PMD 7.29.0 (including CPD), CK, and a separate AI-assisted Java source analyzer (`tools/Measure.java`) were used to build/test the programs and collect baseline evidence. The course analyzer implements explicitly documented conventions for P, Q, LCOM2, and course-style CBO; it is a custom instrument, not a third-party standard. Original tool outputs, measurement rules, source hashes, and verification fixtures are retained. The student independently reproduced all 39 JUnit test passes on Windows; bundled historical validation logs were generated on Linux.

**Experimental boundary:** No Extract Method refactoring has been performed in these original baselines. All future modifications, measurements, interpretation, and any additional LLM involvement should be documented. Actual before/after findings must be reported regardless of improvement, deterioration, or no change.

Upstream CK binaries/source and any other included third-party materials retain their respective copyright notices and licensing conditions. Publishing this repository does not imply that the generated projects are pre-existing industrial open-source systems.
