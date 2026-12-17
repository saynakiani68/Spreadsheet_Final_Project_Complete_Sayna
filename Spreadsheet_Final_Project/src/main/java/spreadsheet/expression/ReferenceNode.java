package spreadsheet.expression;
import spreadsheet.model.CellAddress;
import java.util.Set;
public record ReferenceNode(CellAddress address) implements ExpressionNode {
    public double evaluate(ValueProvider provider) { return provider.numberAt(address); }
    public void dependencies(Set<CellAddress> addresses) { addresses.add(address); }
}
