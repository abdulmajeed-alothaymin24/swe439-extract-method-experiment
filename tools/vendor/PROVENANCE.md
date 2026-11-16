# Analysis-tool provenance

CK was built from unmodified upstream source at commit `8a1ef916d597d33ad619d748b616bb7dbc3f0c36` (2026-04-29). The Maven artifact version is `0.7.1-SNAPSHOT`; the version string alone does not identify this snapshot. Production analyses used this exact bundled JAR with `false 0 true` options. `true` enables field/variable collection needed by CK's TCC/LCC instrumentation.

- Upstream: https://github.com/mauricioaniche/ck
- Pinned source: https://github.com/mauricioaniche/ck/tree/8a1ef916d597d33ad619d748b616bb7dbc3f0c36
- CK JAR SHA-256: `60988b4a7e7c696568b8b30bfe3f70f6e11ae2cd638e8be3cf7de90853f946bd`
- CK sources JAR SHA-256: `26d9a4b74d4b8a68625b061d25f5e753032e3ad039785934ec01d9515e20548f`
- CK source license: Apache-2.0, preserved in `CK-LICENSE.txt`. Dependency notices packaged inside the upstream assembly are retained.
- Build command: `mvn -DskipTests -Dmaven.javadoc.skip=true package`. The tool's own upstream test suite was not executed. The application JUnit suites and local measurement fixtures were executed separately.
- The source JAR, source POM, relevant implementation files, README and successful tool build log are included. CK source was not modified to change any metric definition.

Rebuild on Windows with Git, Maven and JDK 21:

```cmd
git clone https://github.com/mauricioaniche/ck.git ck-tool-source
cd ck-tool-source
git checkout 8a1ef916d597d33ad619d748b616bb7dbc3f0c36
mvn -DskipTests -Dmaven.javadoc.skip=true package
```

PMD/CPD 7.29.0 was downloaded from the official release, not bundled because the user already has it. Release: https://github.com/pmd/pmd/releases/tag/pmd_releases%2F7.29.0 . The executed PMD distribution reported commit `47b3135b2cdd4afa0b4447da91786497b58bc10b`. Its GodClass rule and metric source definitions are included for audit; their original license headers are preserved.

The optional formatter is Google Java Format 1.24.0, Apache-2.0, downloaded from Maven Central. SHA-256: `812f805f58112460edf01bf202a8e61d0fd1f35c0d4fabd54220640776ec57a1`. Its bundled notices remain in the JAR. It formatted all application code before the frozen validation, with no method extraction. Do not format an entire project during treatment unless the same policy is applied consistently and recorded.

Tool binaries are analysis/development instruments; no application runtime depends on CK, PMD or the formatter. Java 21 is the only requirement for the packaged demos. Building tests requires the declared Maven plugins and JUnit artifacts, normally downloaded on the first build.
