package spreadsheet.model;

import java.util.regex.Pattern;

/** Checks the decimal number formats supported by this spreadsheet. */
public final class DecimalNumbers {
    private static final Pattern DECIMAL = Pattern.compile(
            "[+-]?(\\d+(\\.\\d*)?|\\.\\d+)([eE][+-]?\\d+)?");

    private DecimalNumbers() {
    }

    public static boolean isDecimal(String text) {
        return text != null && DECIMAL.matcher(text.trim()).matches();
    }

    public static double parse(String text) {
        if (!isDecimal(text)) {
            throw new IllegalArgumentException("Not a decimal number: " + text);
        }
        double number = Double.parseDouble(text.trim());
        if (!Double.isFinite(number)) {
            throw new IllegalArgumentException("Number is too large: " + text);
        }
        return number;
    }
}
