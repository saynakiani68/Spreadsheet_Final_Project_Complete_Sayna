package spreadsheet.expression;
import spreadsheet.model.CellAddress;
import java.util.*;
public record RangeNode(CellAddress start, CellAddress end) implements ExpressionNode {
    public RangeNode {
        if (start.row()>end.row() || start.column()>end.column())
            throw new IllegalArgumentException("Range must be upper-left to bottom-right");
        if ((long)(end.row()-start.row()+1)*(end.column()-start.column()+1)>1000000)
            throw new IllegalArgumentException("Range too large");
    }
    public double evaluate(ValueProvider provider) { throw new IllegalArgumentException("Ranges may only be used as function arguments"); }
    public void dependencies(Set<CellAddress> addresses) {
        for (int row=start.row();row<=end.row();row++)
            for(int col=start.column();col<=end.column();col++) addresses.add(new CellAddress(row,col));
    }
    public void appendValues(ValueProvider provider, List<Double> values) {
        for (int row=start.row();row<=end.row();row++)
            for(int col=start.column();col<=end.column();col++) values.add(provider.numberAt(new CellAddress(row,col)));
    }
}
