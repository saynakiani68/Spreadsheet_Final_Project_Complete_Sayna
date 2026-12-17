package spreadsheet.ui;

import spreadsheet.model.CellAddress;
import spreadsheet.model.Spreadsheet;
import spreadsheet.storage.SpreadsheetStorage;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Scanner;
import java.util.StringJoiner;

/** Handles console input and output, separately from spreadsheet calculations. */
public final class ConsoleMenu {
    private Spreadsheet sheet = new Spreadsheet();
    private final SpreadsheetStorage storage = new SpreadsheetStorage();
    private final Scanner scanner;
    private final PrintStream out;

    public ConsoleMenu(InputStream in, PrintStream out) {
        scanner = new Scanner(in);
        this.out = out;
    }

    public void run() {
        boolean running = true;
        while (running) {
            out.println("\nSpreadsheet: 1 New, 2 Edit, 3 Clear, 4 View, 5 Inspect, 6 Save, 7 Load, 8 Exit");
            out.print("Choose: ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String option = scanner.nextLine().trim();
            try {
                switch (option) {
                    case "1" -> {
                        sheet = new Spreadsheet();
                        out.println("New spreadsheet created");
                    }
                    case "2" -> {
                        CellAddress address = askAddress();
                        String content = ask("Content: ");
                        sheet.set(address, content);
                        out.println("Saved " + address);
                    }
                    case "3" -> {
                        CellAddress address = askAddress();
                        sheet.set(address, "");
                        out.println("Cleared " + address);
                    }
                    case "4" -> show();
                    case "5" -> {
                        CellAddress address = askAddress();
                        out.println("Original: " + sheet.original(address));
                        out.println("Value: " + sheet.valueAsText(address));
                    }
                    case "6" -> {
                        storage.save(sheet, Path.of(ask("File path: ")));
                        out.println("File saved");
                    }
                    case "7" -> {
                        Spreadsheet loaded = storage.load(Path.of(ask("File path: ")));
                        sheet = loaded;
                        out.println("File loaded");
                    }
                    case "8" -> running = false;
                    default -> out.println("Unknown option");
                }
            } catch (Exception e) {
                out.println("Error: " + e.getMessage());
            }
        }
    }

    private CellAddress askAddress() {
        return CellAddress.parse(ask("Cell address: "));
    }

    private String ask(String prompt) {
        out.print(prompt);
        return scanner.nextLine();
    }


    private void show() {
        int columns = Math.min(sheet.columns(), 30);
        int rows = Math.min(sheet.rows(), 50);

        String[][] values = new String[rows][columns];
        int[] columnWidths = new int[columns];

        // Read the calculated values and find the required column widths.
        for (int col = 1; col <= columns; col++) {
            String columnName = new CellAddress(1, col)
                    .toString()
                    .replaceAll("\\d+$", "");

            columnWidths[col - 1] = columnName.length();

            for (int row = 1; row <= rows; row++) {
                CellAddress address = new CellAddress(row, col);
                String value = sheet.valueAsText(address);

                values[row - 1][col - 1] = value;
                columnWidths[col - 1] = Math.max(
                        columnWidths[col - 1],
                        value.length()
                );
            }
        }

        // Print the column headers.
        out.printf("%-5s", "Row");

        for (int col = 1; col <= columns; col++) {
            String columnName = new CellAddress(1, col)
                    .toString()
                    .replaceAll("\\d+$", "");

            out.print(" | ");
            out.printf("%-" + columnWidths[col - 1] + "s", columnName);
        }

        out.println();

        // Print the spreadsheet rows.
        for (int row = 1; row <= rows; row++) {
            out.printf("%-5d", row);

            for (int col = 1; col <= columns; col++) {
                out.print(" | ");
                out.printf(
                        "%-" + columnWidths[col - 1] + "s",
                        values[row - 1][col - 1]
                );
            }

            out.println();
        }

        if (columns < sheet.columns() || rows < sheet.rows()) {
            out.println("Grid display truncated; use Inspect for other cells");
        }
    }
}