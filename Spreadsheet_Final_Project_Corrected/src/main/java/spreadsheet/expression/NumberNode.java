package spreadsheet.expression;
import spreadsheet.model.CellAddress;
import java.util.Set;
public record NumberNode(double value) implements ExpressionNode {
    public double evaluate(ValueProvider provider) { return value; }
    public void dependencies(Set<CellAddress> addresses) {}
}
