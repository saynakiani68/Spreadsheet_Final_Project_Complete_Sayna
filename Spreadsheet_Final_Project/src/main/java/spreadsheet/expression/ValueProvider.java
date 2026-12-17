package spreadsheet.expression;
import spreadsheet.model.CellAddress;
@FunctionalInterface
public interface ValueProvider { double numberAt(CellAddress address); }
