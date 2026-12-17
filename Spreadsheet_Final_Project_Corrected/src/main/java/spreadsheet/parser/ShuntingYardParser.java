package spreadsheet.parser;
import spreadsheet.expression.*;
import spreadsheet.model.CellAddress;
import java.util.*;

/** A token-based implementation of Dijkstra's shunting-yard algorithm. */
public final class ShuntingYardParser {
    private final Tokenizer tokenizer=new Tokenizer();
    private record FunctionMarker(String name) {}
    private record LeftMarker(boolean function, int argumentCount) {
        LeftMarker increment() { return new LeftMarker(function,argumentCount+1); }
    }
    public ExpressionNode parse(String input) {
        List<Token> tokens=tokenizer.tokenize(input);
        if(tokens.isEmpty()) throw new IllegalArgumentException("Empty expression");
        List<Object> output=new ArrayList<>();
        Deque<Object> operators=new ArrayDeque<>();
        boolean expectingValue=true;
        Token previous=null;
        for(int i=0;i<tokens.size();i++) {
            Token token=tokens.get(i);
            switch(token.kind()) {
                case NUMBER,REFERENCE,RANGE -> {
                    if(!expectingValue) throw new IllegalArgumentException("Missing operator before "+token.text());
                    if(token.kind()==Token.Kind.NUMBER) {
                        double n=Double.parseDouble(token.text());
                        if(!Double.isFinite(n)) throw new IllegalArgumentException("Invalid number");
                        output.add(new NumberNode(n));
                    } else if(token.kind()==Token.Kind.REFERENCE) output.add(new ReferenceNode(CellAddress.parse(token.text())));
                    else {
                        String[] ends=token.text().split(":");
                        output.add(new RangeNode(CellAddress.parse(ends[0]),CellAddress.parse(ends[1])));
                    }
                    expectingValue=false;
                }
                case FUNCTION -> {
                    if(!expectingValue || i+1>=tokens.size() || tokens.get(i+1).kind()!=Token.Kind.LEFT)
                        throw new IllegalArgumentException("Invalid function call: "+token.text());
                    operators.push(new FunctionMarker(token.text()));
                }
                case LEFT -> {
                    if(!expectingValue) throw new IllegalArgumentException("Missing operator before (");
                    boolean isFunction=operators.peek() instanceof FunctionMarker;
                    operators.push(new LeftMarker(isFunction,isFunction?1:0));
                }
                case SEPARATOR -> {
                    if(expectingValue) throw new IllegalArgumentException("Missing function argument");
                    while(!operators.isEmpty() && !(operators.peek() instanceof LeftMarker)) output.add(operators.pop());
                    if(operators.isEmpty() || !((LeftMarker)operators.peek()).function())
                        throw new IllegalArgumentException("; may only separate function arguments");
                    operators.push(((LeftMarker)operators.pop()).increment());
                    expectingValue=true;
                }
                case RIGHT -> {
                    if(expectingValue) throw new IllegalArgumentException("Missing value before )");
                    while(!operators.isEmpty() && !(operators.peek() instanceof LeftMarker)) output.add(operators.pop());
                    if(operators.isEmpty()) throw new IllegalArgumentException("Unmatched closing parenthesis");
                    LeftMarker left=(LeftMarker)operators.pop();
                    if(left.function()) {
                        if(operators.isEmpty() || !(operators.peek() instanceof FunctionMarker)) throw new IllegalArgumentException("Missing function name");
                        output.add(new Call(((FunctionMarker)operators.pop()).name(),left.argumentCount()));
                    }
                    expectingValue=false;
                }
                case OPERATOR -> {
                    String op=token.text();
                    if(expectingValue) {
                        if(!op.equals("-")&&!op.equals("+")) throw new IllegalArgumentException("Operator missing operand: "+op);
                        operators.push(op.equals("-")?"u-":"u+");
                    } else {
                        while(!operators.isEmpty() && operators.peek() instanceof String top &&
                              (priority(top)>priority(op) || priority(top)==priority(op))) output.add(operators.pop());
                        operators.push(op);
                        expectingValue=true;
                    }
                }
            }
            previous=token;
        }
        if(expectingValue) throw new IllegalArgumentException("Expression ends with incomplete operation");
        while(!operators.isEmpty()) {
            Object op=operators.pop();
            if(!(op instanceof String)) throw new IllegalArgumentException("Unclosed parenthesis or function");
            output.add(op);
        }
        Deque<ExpressionNode> nodes=new ArrayDeque<>();
        for(Object item:output) {
            if(item instanceof ExpressionNode node) nodes.push(node);
            else if(item instanceof Call call) {
                if(nodes.size()<call.count()) throw new IllegalArgumentException("Incomplete function arguments");
                List<ExpressionNode> args=new ArrayList<>();
                for(int j=0;j<call.count();j++) args.add(0,nodes.pop());
                nodes.push(new FunctionNode(call.name(),args));
            } else if(item instanceof String op) {
                if(nodes.isEmpty()) throw new IllegalArgumentException("Missing operator operand");
                ExpressionNode right=nodes.pop();
                if(op.startsWith("u")) nodes.push(new UnaryNode(op.charAt(1),right));
                else {
                    if(nodes.isEmpty()) throw new IllegalArgumentException("Missing left operand");
                    nodes.push(new BinaryNode(op.charAt(0),nodes.pop(),right));
                }
            }
        }
        if(nodes.size()!=1) throw new IllegalArgumentException("Invalid expression structure");
        return nodes.pop();
    }
    private record Call(String name,int count) {}
    private static int priority(String op) { return op.startsWith("u")?3:(op.equals("*")||op.equals("/"))?2:1; }
}
