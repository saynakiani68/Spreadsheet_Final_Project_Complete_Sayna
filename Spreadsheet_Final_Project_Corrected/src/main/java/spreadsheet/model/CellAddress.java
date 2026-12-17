package spreadsheet.model;
import java.util.Objects;
import java.util.regex.*;

/** Represents a spreadsheet address such as A1 or AA20. */
public record CellAddress(int row, int column) implements Comparable<CellAddress> {
    private static final Pattern ADDRESS = Pattern.compile("([A-Za-z]+)([1-9][0-9]*)");
    public CellAddress {
        if (row < 1 || column < 1) throw new IllegalArgumentException("Row and column must be positive");
    }
    public static CellAddress parse(String text) {
        if (text == null) throw new IllegalArgumentException("Cell address is null");
        Matcher matcher = ADDRESS.matcher(text.trim());
        if (!matcher.matches()) throw new IllegalArgumentException("Invalid cell address: " + text);
        long column = 0;
        for (char c : matcher.group(1).toUpperCase().toCharArray()) {
            column = column * 26 + (c - 'A' + 1);
            if (column > Integer.MAX_VALUE) throw new IllegalArgumentException("Column too large");
        }
        try { return new CellAddress(Integer.parseInt(matcher.group(2)), (int)column); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Row too large", e); }
    }
    public String toString() {
        int col = column; StringBuilder name = new StringBuilder();
        while (col > 0) { col--; name.append((char)('A' + col % 26)); col /= 26; }
        return name.reverse().toString() + row;
    }
    public int compareTo(CellAddress other) {
        int result = Integer.compare(row, other.row);
        return result != 0 ? result : Integer.compare(column, other.column);
    }
}
