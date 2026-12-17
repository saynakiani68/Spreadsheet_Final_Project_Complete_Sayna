# Corrected project — verification results

## Baseline (original ZIP)
On **17 December 2026**, the student ran Maven Surefire in IntelliJ IDEA:

```text
Tests run: 67, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

This result applies to the **original project**, before the corrections.

## Corrected project (local environment)

- Compiled all main Java sources successfully with **`javac --release 21`**.
- Compiled the full updated `SpreadsheetFinalTest.java` against **real JUnit Jupiter 5.7.0 API JARs** from the professor's sample archive.
- Invoked all **79** `@Test` methods using a local reflection runner, with the **real JUnit assertion implementation**. **79 passed, 0 failed**. This is **not** a Maven Surefire or standard JUnit Platform engine execution.
- The same set also passed in a minimal temporary assertion-compatible test harness; that harness is not distributed with the project.
- Added regression checks for BOM, CRLF, numeric suffixes, overflowing decimals, empty ranges, range text errors, contextual load errors, menu validation, decimal display, and 2,000-cell chains.
- No Maven executable was installed in this runtime. **`mvn clean test` was not run for the corrected project here.**

## Required final verification on student computer

1. Open `Spreadsheet_Final_Project_Corrected/pom.xml` in IntelliJ (Java SDK 21).
2. Open Maven → Lifecycle → **test**.
3. Confirm that all **79 tests** pass with no failures or errors, and `BUILD SUCCESS`.
4. Run `spreadsheet.Main` and confirm save/load, editing, formula updates, and invalid input handling.

## Known limits / choices

- Empty cells in a range contribute zero to MIN/MAX/PROMEDIO, following the explicit empty-to-number rule; this specific aggregate behavior is not separately defined by the professor.
- S2V does not define escaping for semicolons or newlines in plain text, or preserve unused grid dimensions.
- Decimal input allows optional sign, decimal point, and scientific exponent; Java-only numeric suffixes and non-finite results are rejected.
- Numeric **display** uses up to 12 significant digits; calculations keep IEEE 754 `double` precision.
- Final professor-imposed menu syntax was not included in the provided materials.
- Professor JAR excluded from final runtime and distribution; historical adapter source remains in `development/`.
