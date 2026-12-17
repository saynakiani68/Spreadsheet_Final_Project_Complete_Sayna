package spreadsheet.model;
public record NumberContent(double value, String original) implements CellContent {
    public NumberContent(double value) { this(value, Double.toString(value)); }
    public double asNumber() { return value; }
}
