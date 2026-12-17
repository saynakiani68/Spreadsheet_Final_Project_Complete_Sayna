# Example spreadsheet values

Load each `.s2v` through the console menu, or directly with `SpreadsheetStorage.load`.

| Example | Check | Expected |
|---|---|---|
| `01_official_example.s2v` | A1 / C3 | 3 / 7 |
| `02_cell_references.s2v` | C1 / A2 / B2 | 30 / 31 / 62 |
| `03_nested_functions.s2v` | A1 / B1 / C1 | 6 / 5 / 6 |
| `04_ranges.s2v` | C1 / C2 | 10 / 2.5 |
| `05_complex_formula.s2v` | E1 | approximately 34.6111111111 |

Formula function separators are commas in the stored S2V files and semicolons in the in-memory formulas.
