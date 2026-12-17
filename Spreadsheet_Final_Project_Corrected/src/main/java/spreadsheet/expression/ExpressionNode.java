package spreadsheet.expression;
import spreadsheet.model.CellAddress;
import java.util.Set;
/** A node in a formula expression tree. */
public interface ExpressionNode {
    double evaluate(ValueProvider provider);
    void dependencies(Set<CellAddress> addresses);
}
