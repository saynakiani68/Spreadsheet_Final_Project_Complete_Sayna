package spreadsheet.expression;
import spreadsheet.model.CellAddress;
import java.util.*;
public record FunctionNode(String name, List<ExpressionNode> arguments) implements ExpressionNode {
    public FunctionNode {
        name=name.toUpperCase(Locale.ROOT);
        if (!List.of("SUMA","MIN","MAX","PROMEDIO").contains(name)) throw new IllegalArgumentException("Unknown function: "+name);
        if (arguments.isEmpty()) throw new IllegalArgumentException("Function needs at least one argument");
        arguments=List.copyOf(arguments);
    }
    public double evaluate(ValueProvider provider) {
        List<Double> numbers=new ArrayList<>();
        for(ExpressionNode arg:arguments) {
            if(arg instanceof RangeNode range) range.appendValues(provider,numbers);
            else numbers.add(arg.evaluate(provider));
        }
        if(numbers.isEmpty()) throw new IllegalArgumentException("Function has no values");
        double sum=0,min=Double.POSITIVE_INFINITY,max=Double.NEGATIVE_INFINITY;
        for(double number:numbers){sum+=number;min=Math.min(min,number);max=Math.max(max,number);}
        double result=switch(name) {
            case "SUMA" -> sum;
            case "MIN" -> min;
            case "MAX" -> max;
            case "PROMEDIO" -> sum/numbers.size();
            default -> throw new IllegalStateException("Unexpected function");
        };
        if(!Double.isFinite(result)) throw new ArithmeticException("Non-finite function result");
        return result;
    }
    public void dependencies(Set<CellAddress> addresses) { for(ExpressionNode arg:arguments) arg.dependencies(addresses); }
}
