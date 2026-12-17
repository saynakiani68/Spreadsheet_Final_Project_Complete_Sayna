package spreadsheet.model;
/** Holds the address and original content of one spreadsheet cell. */
public final class Cell {
    private final CellAddress address;
    private CellContent content;
    public Cell(CellAddress address, CellContent content) { this.address=address; this.content=content; }
    public CellAddress getAddress() { return address; }
    public CellContent getContent() { return content; }
    void replace(CellContent next) { content=next; }
}
