// Historical Stage 5 demonstration. NOT used by the final build.
// Local compile: javac -cp target/classes:/path/to/expression-factory.jar -d /tmp ProfessorParserStage5Demo.java
// Local run: java -cp target/classes:/path/to/expression-factory.jar:/tmp ProfessorParserStage5Demo
import parser.AbstractFactory;
import parser.AbstractNode;
import parser.ExpressionBuilder;
import spreadsheet.expression.*;
import spreadsheet.model.CellAddress;
import java.util.*;

public class ProfessorParserStage5Demo {
    record Wrapped(ExpressionNode expression) implements AbstractNode {}
    static class Factory implements AbstractFactory {
        public AbstractNode buildOperator(char op,AbstractNode left,AbstractNode right) {
            return new Wrapped(new BinaryNode(op,((Wrapped)left).expression(),((Wrapped)right).expression()));
        }
        public AbstractNode buildFunction(String name,AbstractNode[] args) {
            List<ExpressionNode> nodes=new ArrayList<>();
            for(AbstractNode a:args) nodes.add(((Wrapped)a).expression());
            return new Wrapped(new FunctionNode(name,nodes));
        }
        public AbstractNode buildNumberConstant(double n) {return new Wrapped(new NumberNode(n));}
        public AbstractNode buildTextConstant(String s) {throw new IllegalArgumentException("Text not numeric: "+s);}
        public AbstractNode buildCellReference(String s) {return new Wrapped(new ReferenceNode(CellAddress.parse(s)));}
        public AbstractNode buildError(String s) {throw new IllegalArgumentException("Parser: "+s);}
    }
    public static void main(String[] args) {
        for(String expr:List.of("1+2","3*5+4","1+2*4")) {
            ExpressionBuilder builder=new ExpressionBuilder(new Factory());
            builder.buildExpression(expr);
            double answer=((Wrapped)builder.getExpression()).expression().evaluate(a->0);
            System.out.println(expr+" = "+answer);
        }
    }
}
