package spreadsheet.model;
public record FormulaContent(String original) implements CellContent {
    public FormulaContent {
        if (original == null || !original.startsWith("=")) throw new IllegalArgumentException("Formula must begin with =");
    }
}
