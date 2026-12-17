package spreadsheet.model;
import spreadsheet.expression.*;
import spreadsheet.parser.ShuntingYardParser;
import spreadsheet.dependency.DependencyGraph;
import java.util.*;

/** Stores spreadsheet cells and evaluates formulas without depending on the console or storage. */
public final class Spreadsheet {
    private Map<CellAddress,Cell> cells=new HashMap<>();
    private Map<CellAddress,ExpressionNode> formulas=new HashMap<>();
    private Map<CellAddress,Double> values=new HashMap<>();
    private DependencyGraph graph=new DependencyGraph(Map.of());
    private final ShuntingYardParser parser=new ShuntingYardParser();
    private int minimumRows,minimumColumns;
    private long evaluations;
    public Spreadsheet() { this(1,1); }
    public Spreadsheet(int rows,int columns) {
        if(rows<1 || columns<1) throw new IllegalArgumentException("Dimensions must be positive");
        minimumRows=rows;minimumColumns=columns;
    }
    public int rows() { return Math.max(minimumRows,cells.keySet().stream().mapToInt(CellAddress::row).max().orElse(1)); }
    public int columns() { return Math.max(minimumColumns,cells.keySet().stream().mapToInt(CellAddress::column).max().orElse(1)); }
    public long evaluationCount() { return evaluations; }
    public Set<CellAddress> populatedAddresses() {return Collections.unmodifiableSet(cells.keySet());}
    public String original(String coordinate) {return original(CellAddress.parse(coordinate));}
    public String original(CellAddress address) {Cell cell=cells.get(address);return cell==null?"":cell.getContent().original();}
    public String valueAsText(String coordinate) {return valueAsText(CellAddress.parse(coordinate));}
    public String valueAsText(CellAddress address) {
        Cell cell=cells.get(address);
        if(cell==null)return "";
        if(cell.getContent() instanceof FormulaContent) return format(numberAt(address));
        return cell.getContent().asText();
    }
    public double numberAt(String coordinate) {return numberAt(CellAddress.parse(coordinate));}
    public double numberAt(CellAddress address) {
        Cell cell=cells.get(address);
        if(cell==null)return 0;
        if(!(cell.getContent() instanceof FormulaContent))return cell.getContent().asNumber();
        if(!values.containsKey(address)) throw new IllegalStateException("Missing calculated value in "+address);
        return values.get(address);
    }
    public static String format(double value) {
        if(value==0)return "0";
        if(value==(long)value && value<Long.MAX_VALUE && value>Long.MIN_VALUE) return Long.toString((long)value);
        if (Double.isFinite(value)) {
            return java.math.BigDecimal.valueOf(value)
                    .round(new java.math.MathContext(12))
                    .stripTrailingZeros().toPlainString();
        }
        return Double.toString(value);
    }
    public void set(String coordinate,String text) {set(CellAddress.parse(coordinate),text);}
    public void set(CellAddress address,String text) {
        if(text==null) throw new IllegalArgumentException("Null cell content");
        // Preserve already parsed trees: only the edited formula is parsed again.
        Map<CellAddress,Cell> newCells=new HashMap<>(cells);
        Map<CellAddress,ExpressionNode> newFormulas=new HashMap<>(formulas);
        if(text.isEmpty()) {
            newCells.remove(address);newFormulas.remove(address);
        } else {
            CellContent content=CellContentFactory.fromText(text);
            newCells.put(address,new Cell(address,content));
            if(content instanceof FormulaContent formula)
                newFormulas.put(address,parser.parse(formula.original()));
            else newFormulas.remove(address);
        }
        Candidate candidate=fromParsed(newCells,newFormulas);
        // Only changed formulas and their dependents are re-evaluated. Other cache entries are reused.
        Set<CellAddress> affected=graph.affectedBy(address);
        affected.addAll(candidate.graph.affectedBy(address));
        affected.add(address);
        Map<CellAddress,Double> cache=new HashMap<>(values);
        for(CellAddress item:affected)cache.remove(item);
        evaluateMissing(candidate, cache);
        commit(candidate,cache);
    }
    /** Load an entire file atomically, allowing forward cell references. */
    public void replaceAll(Map<CellAddress,String> entries) {
        Candidate candidate=prepare(entries);
        Map<CellAddress,Double> cache=new HashMap<>();
        evaluateMissing(candidate, cache);
        commit(candidate,cache);
    }
    private record Candidate(Map<CellAddress,Cell> cells,Map<CellAddress,ExpressionNode> formulas,DependencyGraph graph) {}
    private Candidate prepare(Map<CellAddress,String> data) {
        Map<CellAddress,Cell> nextCells=new HashMap<>();
        Map<CellAddress,ExpressionNode> nextFormulas=new HashMap<>();
        Map<CellAddress,Set<CellAddress>> links=new HashMap<>();
        for(var entry:data.entrySet()) {
            if(entry.getValue()==null || entry.getValue().isEmpty())continue;
            CellContent content=CellContentFactory.fromText(entry.getValue());
            nextCells.put(entry.getKey(),new Cell(entry.getKey(),content));
            if(content instanceof FormulaContent formula) {
                ExpressionNode node;
                try {
                    node = parser.parse(formula.original());
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("Error in cell " + entry.getKey() + ": " + e.getMessage(), e);
                }
                Set<CellAddress> refs=new HashSet<>();node.dependencies(refs);
                nextFormulas.put(entry.getKey(),node);links.put(entry.getKey(),refs);
            }
        }
        return new Candidate(nextCells,nextFormulas,new DependencyGraph(links));
    }
    private Candidate fromParsed(Map<CellAddress,Cell> nextCells,Map<CellAddress,ExpressionNode> nextFormulas) {
        Map<CellAddress,Set<CellAddress>> links=new HashMap<>();
        for(var entry:nextFormulas.entrySet()) {
            Set<CellAddress> refs=new HashSet<>();
            entry.getValue().dependencies(refs);
            links.put(entry.getKey(),refs);
        }
        return new Candidate(nextCells,nextFormulas,new DependencyGraph(links));
    }
    /** Evaluate formula cells in dependency order, without recursive cell evaluation. */
    private void evaluateMissing(Candidate candidate, Map<CellAddress, Double> cache) {
        Set<CellAddress> missing = new HashSet<>(candidate.formulas.keySet());
        missing.removeAll(cache.keySet());

        Map<CellAddress, Integer> remaining = new HashMap<>();
        Map<CellAddress, Set<CellAddress>> dependents = new HashMap<>();
        for (CellAddress address : missing) {
            int count = 0;
            for (CellAddress ref : candidate.graph.referencesOf(address)) {
                if (missing.contains(ref)) {
                    count++;
                    dependents.computeIfAbsent(ref, key -> new HashSet<>()).add(address);
                }
            }
            remaining.put(address, count);
        }

        Deque<CellAddress> ready = new ArrayDeque<>();
        for (var entry : remaining.entrySet()) {
            if (entry.getValue() == 0) {
                ready.add(entry.getKey());
            }
        }

        while (!ready.isEmpty()) {
            CellAddress address = ready.remove();
            ExpressionNode node = candidate.formulas.get(address);
            double result;
            try {
                result = node.evaluate(ref -> {
                    Double cached = cache.get(ref);
                    if (cached != null) {
                        return cached;
                    }
                    Cell cell = candidate.cells.get(ref);
                    if (cell == null) {
                        return 0;
                    }
                    if (candidate.formulas.containsKey(ref)) {
                        throw new IllegalStateException("Uncalculated reference " + ref);
                    }
                    return cell.getContent().asNumber();
                });
            } catch (IllegalArgumentException | ArithmeticException | IllegalStateException e) {
                throw new IllegalArgumentException("Error in cell " + address + ": " + e.getMessage(), e);
            }
            if (!Double.isFinite(result)) {
                throw new ArithmeticException("Invalid result in cell " + address);
            }
            cache.put(address, result);
            evaluations++;
            for (CellAddress dependent : dependents.getOrDefault(address, Set.of())) {
                int count = remaining.get(dependent) - 1;
                remaining.put(dependent, count);
                if (count == 0) {
                    ready.add(dependent);
                }
            }
        }
    }
    private void commit(Candidate candidate,Map<CellAddress,Double> cache) {
        cells=candidate.cells;formulas=candidate.formulas;graph=candidate.graph;values=cache;
    }
}
