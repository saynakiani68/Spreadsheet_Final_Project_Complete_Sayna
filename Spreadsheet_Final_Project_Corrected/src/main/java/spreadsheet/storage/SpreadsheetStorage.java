package spreadsheet.storage;

import spreadsheet.model.CellAddress;
import spreadsheet.model.Spreadsheet;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads and writes the S2V format required by the professor. */
public final class SpreadsheetStorage {
    private static final Pattern ERROR_CELL = Pattern.compile("\\b(?:cell |involving |in )([A-Z]+[1-9][0-9]*)\\b");

    public void save(Spreadsheet sheet, Path file) throws IOException {
        List<String> rows = new ArrayList<>();
        int lastRow = sheet.populatedAddresses().stream()
                .mapToInt(CellAddress::row).max().orElse(0);

        for (int row = 1; row <= lastRow; row++) {
            int lastColumn = 0;
            for (CellAddress address : sheet.populatedAddresses()) {
                if (address.row() == row) {
                    lastColumn = Math.max(lastColumn, address.column());
                }
            }

            List<String> fields = new ArrayList<>();
            for (int col = 1; col <= lastColumn; col++) {
                String value = sheet.original(new CellAddress(row, col));
                if (value.contains("\n") || value.contains("\r")) {
                    throw new IOException("S2V cannot represent cell line breaks");
                }
                if (value.startsWith("=")) {
                    value = rewriteSeparators(value, ';', ',');
                } else if (value.contains(";")) {
                    throw new IOException("S2V cannot represent semicolons in text cells");
                }
                fields.add(value);
            }
            rows.add(String.join(";", fields));
        }
        Files.writeString(file, String.join("\n", rows), StandardCharsets.UTF_8);
    }

    public Spreadsheet load(Path file) throws IOException {
        String contents = Files.readString(file, StandardCharsets.UTF_8);
        if (contents.startsWith("\uFEFF")) {
            contents = contents.substring(1);
        }

        Map<CellAddress, String> data = new LinkedHashMap<>();
        if (!contents.isEmpty()) {
            String[] lines = contents.split("\r?\n", -1);
            int count = lines.length;
            if (lines[count - 1].isEmpty()) {
                count--;
            }
            for (int row = 0; row < count; row++) {
                String[] fields = lines[row].split(";", -1);
                for (int col = 0; col < fields.length; col++) {
                    String text = fields[col];
                    if (!text.isEmpty()) {
                        CellAddress address = new CellAddress(row + 1, col + 1);
                        data.put(address, text.startsWith("=")
                                ? rewriteSeparators(text, ',', ';') : text);
                    }
                }
            }
        }

        Spreadsheet sheet = new Spreadsheet();
        try {
            sheet.replaceAll(data);
        } catch (IllegalArgumentException | ArithmeticException | IllegalStateException e) {
            Matcher matcher = ERROR_CELL.matcher(e.getMessage() == null ? "" : e.getMessage());
            if (matcher.find()) {
                CellAddress address = CellAddress.parse(matcher.group(1));
                throw new IOException("Line " + address.row() + ", cell " + address + ": " + e.getMessage(), e);
            }
            throw new IOException("Cannot load S2V: " + e.getMessage(), e);
        }
        return sheet;
    }

    private static String rewriteSeparators(String value, char oldChar, char newChar) {
        StringBuilder result = new StringBuilder();
        int depth = 0;
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '(') {
                depth++;
            } else if (ch == ')') {
                depth--;
            }
            if (ch == oldChar && depth > 0) {
                ch = newChar;
            }
            result.append(ch);
        }
        return result.toString();
    }
}
