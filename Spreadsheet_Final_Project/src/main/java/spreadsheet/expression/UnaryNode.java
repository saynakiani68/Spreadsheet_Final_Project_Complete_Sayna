package spreadsheet.expression;
import spreadsheet.model.CellAddress;
import java.util.Set;
public record UnaryNode(char operator, ExpressionNode child) implements ExpressionNode {
    public double evaluate(ValueProvider provider) { return operator=='-'?-child.evaluate(provider):child.evaluate(provider); }
    public void dependencies(Set<CellAddress> addresses) { child.dependencies(addresses); }
}
