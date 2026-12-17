package spreadsheet.parser;
record Token(Kind kind, String text) {
    enum Kind { NUMBER, REFERENCE, RANGE, FUNCTION, OPERATOR, LEFT, RIGHT, SEPARATOR }
}
