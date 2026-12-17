# Spreadsheet Final Project

**Universitat Politècnica de Catalunya (UPC) — Software Engineering**

**Student:** Sayna Kiani · **Academic year:** 2026–2027

**Java:** 21 · **Build:** Maven · **Testing:** JUnit 5

## What the program does

This is a small spreadsheet application controlled through a text menu. A cell can contain text, a number, or a formula beginning with `=`.

The program can calculate formulas, read values from other cells, detect circular references, use functions and rectangular ranges, and save or load S2V files.

It also displays spreadsheet values in a table with row numbers and column names.

## Examples

- `=1+2*3` → 7
- `=A1+B1` → adds the values of two cells
- `=SUMA(1;2;3)` → 6
- `=SUMA(A1:B2)` → sum of a rectangular range
- `=PROMEDIO(A1;B1;10)` → average of three values
- `=MAX(A1:B5)` → maximum value in a range

**Required functions:** SUMA, MIN, MAX, PROMEDIO.

When a referenced cell changes, dependent formula results are updated automatically.

If a formula is invalid or creates a circular reference, the program rejects the change and keeps the previous valid content.

## Run in IntelliJ IDEA

1. Open the project directory containing `pom.xml`.
2. Select **JDK 21**.
3. Click **Reload All Maven Projects**.
4. Run `spreadsheet.Main` to open the console menu.
5. Open **Maven → Lifecycle → test** to run the JUnit tests.

You can also run the tests from a terminal with Maven installed:

```bash
mvn clean test
```

## Console menu

The program provides eight options:

1. **New** — Create a new spreadsheet.
2. **Edit** — Set or change a cell's content.
3. **Clear** — Remove a cell's content.
4. **View** — Display calculated values in a table with rows and columns.
5. **Inspect** — Show a cell's original content and calculated value.
6. **Save** — Save the spreadsheet as an S2V file.
7. **Load** — Load a spreadsheet from an S2V file.
8. **Exit** — Close the program.

Sample S2V files are available in the `examples/` directory. They can be loaded by selecting **Load** and entering the file path.

## Design

The application separates the spreadsheet model, parser, expression tree, dependency graph, storage, and console menu.

The expression tree uses the **Composite Pattern** to represent and evaluate mathematical formulas.

The final parser uses the **Shunting Yard algorithm** and does not depend on the professor's Parser JAR.

A separate demonstration of the professor's Parser integration is included in `development/professor_parser/`.

The `diagrams/` directory contains architecture and workflow diagrams.

The `reports/` directory contains the implementation report.

## S2V storage

The application uses S2V (Semicolon Separated Values) files.

Semicolons separate spreadsheet cells. Inside formulas, semicolons used between function arguments are replaced with commas when saving and restored when loading.

The application preserves the original formulas and recalculates their values after loading.

The S2V format does not define an escape method for semicolons or line breaks inside plain text. The application rejects unsupported content to prevent incorrect files.

Unused spreadsheet dimensions are not preserved in the saved file.

## Testing

The project was tested using Java 21, Maven, and JUnit 5 in IntelliJ IDEA.

**Final test results:**

| Test result | Value |
|---|---|
| Tests run | 79 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build result | BUILD SUCCESS |

All 79 JUnit 5 tests passed successfully on December 17, 2026.

The tests cover formula evaluation, cell references, circular dependencies, functions, ranges, S2V storage, and error handling.

I also tested the console menu manually, including the table view, formula calculations, cell updates, and saving and loading spreadsheets.

More testing details are available in `TEST_RESULTS.md`.

