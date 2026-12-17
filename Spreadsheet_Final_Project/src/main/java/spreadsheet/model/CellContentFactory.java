package spreadsheet.model;

/** Creates the correct content type from user input. */
public final class CellContentFactory {
    private CellContentFactory() {
    }

    public static CellContent fromText(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Cell input must not be null");
        }
        if (input.startsWith("=")) {
            return new FormulaContent(input);
        }
        if (input.isEmpty()) {
            return new TextContent("");
        }
        if (DecimalNumbers.isDecimal(input)) {
            try {
                return new NumberContent(DecimalNumbers.parse(input), input);
            } catch (IllegalArgumentException ignored) {
                // An overflowing decimal stays text rather than becoming Infinity.
            }
        }
        return new TextContent(input);
    }
}
