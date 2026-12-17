package spreadsheet.model;
public interface CellContent {
    String original();
    default double asNumber() { throw new IllegalArgumentException("Content is not numeric: " + original()); }
    default String asText() { return original(); }
}
