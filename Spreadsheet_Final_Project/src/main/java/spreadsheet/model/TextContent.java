package spreadsheet.model;

/** Text can be read as a number only when it represents a decimal value. */
public record TextContent(String original) implements CellContent {
    @Override
    public double asNumber() {
        if (original.isEmpty()) {
            return 0;
        }
        try {
            return DecimalNumbers.parse(original);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Cannot convert text to number: " + original, e);
        }
    }
}
