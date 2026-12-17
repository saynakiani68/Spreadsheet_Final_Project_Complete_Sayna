package spreadsheet.expression;
import spreadsheet.model.CellAddress;
import java.util.Set;
public record BinaryNode(char operator, ExpressionNode left, ExpressionNode right) implements ExpressionNode {
    public double evaluate(ValueProvider provider) {
        double a=left.evaluate(provider), b=right.evaluate(provider);
        double value=switch (operator) {
            case '+' -> a+b;
            case '-' -> a-b;
            case '*' -> a*b;
            case '/' -> { if (b==0) throw new ArithmeticException("Division by zero"); yield a/b; }
            default -> throw new IllegalArgumentException("Unknown operator: "+operator);
        };
        if (!Double.isFinite(value)) throw new ArithmeticException("Non-finite result");
        return value;
    }
    public void dependencies(Set<CellAddress> addresses) {left.dependencies(addresses);right.dependencies(addresses);}
}
