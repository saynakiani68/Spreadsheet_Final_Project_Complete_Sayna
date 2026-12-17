package spreadsheet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import spreadsheet.model.*;
import spreadsheet.expression.*;
import spreadsheet.parser.*;
import spreadsheet.storage.*;
import spreadsheet.ui.*;

class SpreadsheetFinalTest {
    @Test void addressA1() throws Exception {
        CellAddress a=CellAddress.parse("A1"); assertEquals(1,a.row());assertEquals(1,a.column());assertEquals("A1",a.toString());
    }
    @Test void addressZ10() throws Exception {
        CellAddress a=CellAddress.parse("Z10"); assertEquals(10,a.row());assertEquals(26,a.column());assertEquals("Z10",a.toString());
    }
    @Test void addressAA1() throws Exception {
        CellAddress a=CellAddress.parse("AA1"); assertEquals(1,a.row());assertEquals(27,a.column());assertEquals("AA1",a.toString());
    }
    @Test void addressAZ100() throws Exception {
        CellAddress a=CellAddress.parse("AZ100"); assertEquals(100,a.row());assertEquals(52,a.column());assertEquals("AZ100",a.toString());
    }
    @Test void addressBA1() throws Exception {
        CellAddress a=CellAddress.parse("BA1"); assertEquals(1,a.row());assertEquals(53,a.column());assertEquals("BA1",a.toString());
    }
    @Test void addressABC999() throws Exception {
        CellAddress a=CellAddress.parse("ABC999"); assertEquals(999,a.row());assertEquals(731,a.column());assertEquals("ABC999",a.toString());
    }
    @Test void rejectAddress0() throws Exception {
        assertThrows(IllegalArgumentException.class,()->CellAddress.parse("A0"));
    }
    @Test void rejectAddress1() throws Exception {
        assertThrows(IllegalArgumentException.class,()->CellAddress.parse("1A"));
    }
    @Test void rejectAddress2() throws Exception {
        assertThrows(IllegalArgumentException.class,()->CellAddress.parse("A-2"));
    }
    @Test void rejectAddress3() throws Exception {
        assertThrows(IllegalArgumentException.class,()->CellAddress.parse(""));
    }
    @Test void rejectAddress4() throws Exception {
        assertThrows(IllegalArgumentException.class,()->CellAddress.parse("A"));
    }
    @Test void rejectAddress5() throws Exception {
        assertThrows(IllegalArgumentException.class,()->CellAddress.parse("AAA00"));
    }
    @Test void rejectAddress6() throws Exception {
        assertThrows(IllegalArgumentException.class,()->CellAddress.parse("ZZ9999999999999"));
    }
    @Test void parseradd() throws Exception {
        assertEquals(3.0,new ShuntingYardParser().parse("=1+2").evaluate(a->0),0.00001);
    }
    @Test void parserprecedence() throws Exception {
        assertEquals(9.0,new ShuntingYardParser().parse("=1+2*4").evaluate(a->0),0.00001);
    }
    @Test void parserparens() throws Exception {
        assertEquals(12.0,new ShuntingYardParser().parse("=(1+2)*4").evaluate(a->0),0.00001);
    }
    @Test void parsersub() throws Exception {
        assertEquals(7.0,new ShuntingYardParser().parse("=10-3").evaluate(a->0),0.00001);
    }
    @Test void parserdivision() throws Exception {
        assertEquals(3.5,new ShuntingYardParser().parse("=7/2").evaluate(a->0),0.00001);
    }
    @Test void parserdecimals() throws Exception {
        assertEquals(3.5,new ShuntingYardParser().parse("=2.5+1").evaluate(a->0),0.00001);
    }
    @Test void parserunary() throws Exception {
        assertEquals(-6.0,new ShuntingYardParser().parse("=-2*3").evaluate(a->0),0.00001);
    }
    @Test void parsernestedUnary() throws Exception {
        assertEquals(4.0,new ShuntingYardParser().parse("=-(-4)").evaluate(a->0),0.00001);
    }
    @Test void parsersum() throws Exception {
        assertEquals(6.0,new ShuntingYardParser().parse("=SUMA(1;2;3)").evaluate(a->0),0.00001);
    }
    @Test void parsermin() throws Exception {
        assertEquals(2.0,new ShuntingYardParser().parse("=MIN(3;7;2)").evaluate(a->0),0.00001);
    }
    @Test void parsermax() throws Exception {
        assertEquals(7.0,new ShuntingYardParser().parse("=MAX(3;7;2)").evaluate(a->0),0.00001);
    }
    @Test void parseraverage() throws Exception {
        assertEquals(20.0,new ShuntingYardParser().parse("=PROMEDIO(10;20;30)").evaluate(a->0),0.00001);
    }
    @Test void parsernested() throws Exception {
        assertEquals(5.0,new ShuntingYardParser().parse("=MAX(5;MIN(8;3))").evaluate(a->0),0.00001);
    }
    @Test void parserfunctionWithArithmetic() throws Exception {
        assertEquals(15.0,new ShuntingYardParser().parse("=SUMA(1+2;3*4)").evaluate(a->0),0.00001);
    }
    @Test void invalidFormula0() throws Exception {
        assertThrows(IllegalArgumentException.class,()->new ShuntingYardParser().parse("="));
    }
    @Test void invalidFormula1() throws Exception {
        assertThrows(IllegalArgumentException.class,()->new ShuntingYardParser().parse("=1+"));
    }
    @Test void invalidFormula2() throws Exception {
        assertThrows(IllegalArgumentException.class,()->new ShuntingYardParser().parse("=(2+3"));
    }
    @Test void invalidFormula3() throws Exception {
        assertThrows(IllegalArgumentException.class,()->new ShuntingYardParser().parse("=2 3"));
    }
    @Test void invalidFormula4() throws Exception {
        assertThrows(IllegalArgumentException.class,()->new ShuntingYardParser().parse("=SUMA()"));
    }
    @Test void invalidFormula5() throws Exception {
        assertThrows(IllegalArgumentException.class,()->new ShuntingYardParser().parse("=MAX(1;)"));
    }
    @Test void invalidFormula6() throws Exception {
        assertThrows(IllegalArgumentException.class,()->new ShuntingYardParser().parse("=MAX(;1)"));
    }
    @Test void invalidFormula7() throws Exception {
        assertThrows(IllegalArgumentException.class,()->new ShuntingYardParser().parse("=1;;2"));
    }
    @Test void invalidFormula8() throws Exception {
        assertThrows(IllegalArgumentException.class,()->new ShuntingYardParser().parse("=1,2"));
    }
    @Test void invalidFormula9() throws Exception {
        assertThrows(IllegalArgumentException.class,()->new ShuntingYardParser().parse("=MIN(2;3"));
    }
    @Test void invalidFormula10() throws Exception {
        assertThrows(IllegalArgumentException.class,()->new ShuntingYardParser().parse("=1+)2"));
    }
    @Test void invalidFormula11() throws Exception {
        assertThrows(IllegalArgumentException.class,()->new ShuntingYardParser().parse("=POTATO(1)"));
    }
    @Test void invalidFormula12() throws Exception {
        assertThrows(IllegalArgumentException.class,()->new ShuntingYardParser().parse("=A1:B0"));
    }
    @Test void invalidFormula13() throws Exception {
        assertThrows(IllegalArgumentException.class,()->new ShuntingYardParser().parse("=1/"));
    }
    @Test void invalidFormula14() throws Exception {
        assertThrows(IllegalArgumentException.class,()->new ShuntingYardParser().parse("=SUMA(1;;2)"));
    }
    @Test void invalidFormula15() throws Exception {
        assertThrows(IllegalArgumentException.class,()->new ShuntingYardParser().parse("=A1:B0"));
    }
    @Test void manualTree() throws Exception {
        ExpressionNode tree=new BinaryNode('+',new NumberNode(1),new BinaryNode('*',new NumberNode(3),new NumberNode(5)));assertEquals(16,tree.evaluate(a->0),0.00001);
    }
    @Test void divisionByZero() throws Exception {
        assertThrows(ArithmeticException.class,()->new ShuntingYardParser().parse("=1/0").evaluate(a->0));
    }
    @Test void numericText() throws Exception {
        assertEquals(1.2,new TextContent("1.2").asNumber(),0.00001);assertEquals(0,new TextContent("").asNumber(),0.00001);
    }
    @Test void badNumericText() throws Exception {
        assertThrows(IllegalArgumentException.class,()->new TextContent("ABC").asNumber());
    }
    @Test void contentFactory() throws Exception {
        assertTrue(CellContentFactory.fromText("=1+2") instanceof FormulaContent);assertTrue(CellContentFactory.fromText("3.2") instanceof NumberContent);assertTrue(CellContentFactory.fromText("abc") instanceof TextContent);
    }
    @Test void referenceAndUpdate() throws Exception {
        Spreadsheet s=new Spreadsheet();s.set("A1","10");s.set("B1","=A1*2");s.set("C1","=B1+5");assertEquals(25,s.numberAt("C1"),0.001);s.set("A1","15");assertEquals(35,s.numberAt("C1"),0.001);
    }
    @Test void directCycle() throws Exception {
        Spreadsheet s=new Spreadsheet();assertThrows(IllegalArgumentException.class,()->s.set("A1","=A1+1"));assertEquals("",s.original("A1"));
    }
    @Test void indirectCycle() throws Exception {
        Spreadsheet s=new Spreadsheet();s.set("A1","=B1+1");assertThrows(IllegalArgumentException.class,()->s.set("B1","=A1+1"));assertEquals("",s.original("B1"));
    }
    @Test void longCycle() throws Exception {
        Spreadsheet s=new Spreadsheet();s.set("A1","=B1+1");s.set("B1","=C1+2");assertThrows(IllegalArgumentException.class,()->s.set("C1","=A1"));
    }
    @Test void rangeCycle() throws Exception {
        Spreadsheet s=new Spreadsheet();s.set("A1","=SUMA(B1:B2)");assertThrows(IllegalArgumentException.class,()->s.set("B2","=A1+1"));
    }
    @Test void rangeRectangular() throws Exception {
        Spreadsheet s=new Spreadsheet();s.set("A1","1");s.set("B1","2");s.set("A2","3");s.set("B2","4");s.set("C1","=SUMA(A1:B2)");assertEquals(10,s.numberAt("C1"),0.001);
    }
    @Test void rangeRejectedReverse() throws Exception {
        assertThrows(IllegalArgumentException.class,()->new ShuntingYardParser().parse("=SUMA(B2:A1)"));
    }
    @Test void rangeNested() throws Exception {
        Spreadsheet s=new Spreadsheet();s.set("A1","10");s.set("B1","20");s.set("C1","=PROMEDIO(A1:B1)");assertEquals(15,s.numberAt("C1"),0.001);
    }
    @Test void unrelatedNotReevaluated() throws Exception {
        Spreadsheet s=new Spreadsheet();s.set("A1","1");s.set("B1","=A1+1");s.set("Z1","=5+3");long before=s.evaluationCount();s.set("A1","2");assertEquals(1,s.evaluationCount()-before);assertEquals(8,s.numberAt("Z1"),0.001);
    }
    @Test void transactionalInvalidFormula() throws Exception {
        Spreadsheet s=new Spreadsheet();s.set("A1","10");assertThrows(IllegalArgumentException.class,()->s.set("A1","=1+"));assertEquals("10",s.original("A1"));
    }
    @Test void transactionalInvalidValue() throws Exception {
        Spreadsheet s=new Spreadsheet();s.set("A1","3");s.set("B1","=A1+1");assertThrows(IllegalArgumentException.class,()->s.set("A1","hello"));assertEquals("3",s.original("A1"));assertEquals(4,s.numberAt("B1"),0.001);
    }
    @Test void clearCell() throws Exception {
        Spreadsheet s=new Spreadsheet();s.set("A1","5");s.set("B1","=A1+1");s.set("A1","");assertEquals(1,s.numberAt("B1"),0.001);
    }
    @Test void forwardReferences() throws Exception {
        Spreadsheet s=new Spreadsheet();s.replaceAll(Map.of(CellAddress.parse("A1"),"=B1+1",CellAddress.parse("B1"),"5"));assertEquals(6,s.numberAt("A1"),0.001);
    }
    @Test void officialS2V() throws Exception {
        Spreadsheet s=new Spreadsheet();s.replaceAll(Map.of(CellAddress.parse("A1"),"=C1+C2",CellAddress.parse("B1"),"4",CellAddress.parse("C1"),"1",CellAddress.parse("C2"),"2",CellAddress.parse("B3"),"TOTAL",CellAddress.parse("C3"),"=A1+B1"));Path path=Files.createTempFile("official",".s2v");try{new SpreadsheetStorage().save(s,path);assertEquals("=C1+C2;4;1\n;;2\n;TOTAL;=A1+B1",Files.readString(path));assertEquals(7,new SpreadsheetStorage().load(path).numberAt("C3"),0.001);}finally{Files.delete(path);}
    }
    @Test void functionRoundTrip() throws Exception {
        Spreadsheet s=new Spreadsheet();s.set("A1","=SUMA(1;2;3)");Path path=Files.createTempFile("function",".s2v");try{new SpreadsheetStorage().save(s,path);assertEquals("=SUMA(1,2,3)",Files.readString(path));Spreadsheet copy=new SpreadsheetStorage().load(path);assertEquals("=SUMA(1;2;3)",copy.original("A1"));assertEquals(6,copy.numberAt("A1"),0.001);}finally{Files.delete(path);}
    }
    @Test void saveSemicolonTextRejected() throws Exception {
        Spreadsheet s=new Spreadsheet();s.set("A1","hello;world");Path path=Files.createTempFile("text",".s2v");try{assertThrows(java.io.IOException.class,()->new SpreadsheetStorage().save(s,path));}finally{Files.delete(path);}
    }
    @Test void emptyStorage() throws Exception {
        Spreadsheet s=new Spreadsheet();Path path=Files.createTempFile("empty",".s2v");try{new SpreadsheetStorage().save(s,path);assertEquals("",Files.readString(path));assertEquals("",new SpreadsheetStorage().load(path).original("A1"));}finally{Files.delete(path);}
    }
    @Test void menuEndToEnd() throws Exception {
        String scripted="2\nA1\n10\n2\nB1\n=A1*2\n5\nB1\n8\n";ByteArrayOutputStream data=new ByteArrayOutputStream();new ConsoleMenu(new ByteArrayInputStream(scripted.getBytes(StandardCharsets.UTF_8)),new PrintStream(data)).run();assertTrue(data.toString().contains("Value: 20"));
    }
    @Test void complexOfficialFormula() throws Exception {
        Spreadsheet s=new Spreadsheet();s.set("A1","2");s.set("A2","3");s.set("B2","4");s.set("B6","6");s.set("C1","7");s.set("D6","10");s.set("D8","4");s.set("F1","=1+A1*((SUMA(A2:B5;PROMEDIO(B6:D8);C1;27)/4)+(D6-D8))");assertEquals(1+2*((3+4+20.0/9+7+27)/4+(10-4)),s.numberAt("F1"),1e-8);
    }

    @Test void utf8BomLoad() throws Exception {
        Path path = Files.createTempFile("bom", ".s2v");
        try {
            Files.writeString(path, "\uFEFF=C1+C2;4;1\n;;2\n;TOTAL;=A1+B1", StandardCharsets.UTF_8);
            Spreadsheet sheet = new SpreadsheetStorage().load(path);
            assertEquals("=C1+C2", sheet.original("A1"));
            assertEquals(7, sheet.numberAt("C3"), 0.00001);
        } finally {
            Files.deleteIfExists(path);
        }
    }

    @Test void crlfLoadWithTrailingNewline() throws Exception {
        Path path = Files.createTempFile("windows", ".s2v");
        try {
            Files.writeString(path, "15;20;=A1+B1\r\n\r\n", StandardCharsets.UTF_8);
            Spreadsheet sheet = new SpreadsheetStorage().load(path);
            assertEquals(35, sheet.numberAt("C1"), 0.00001);
        } finally {
            Files.deleteIfExists(path);
        }
    }

    @Test void numberSuffixesRemainText() {
        for (String value : List.of("5f", "3d", "NaN", "Infinity", "0x1.0p2", "12abc")) {
            assertTrue(CellContentFactory.fromText(value) instanceof TextContent);
            assertThrows(IllegalArgumentException.class, () -> new TextContent(value).asNumber());
        }
    }

    @Test void supportedDecimalNumbers() {
        for (String value : List.of("0", "10", "-5", "3.14", "-0.25", ".5", "1.", "1e3", "-2.5E-2")) {
            assertTrue(CellContentFactory.fromText(value) instanceof NumberContent);
        }
    }

    @Test void enormousNumberRemainsText() {
        assertTrue(CellContentFactory.fromText("1e9999") instanceof TextContent);
        assertThrows(IllegalArgumentException.class, () -> new TextContent("1e9999").asNumber());
    }

    @Test void emptyRangeValuesAreZeroAsSpecifiedForNumericConversion() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.set("A1", "2");
        sheet.set("B1", "=SUMA(A1:A3)");
        sheet.set("C1", "=MIN(A1:A3)");
        sheet.set("D1", "=MAX(A1:A3)");
        sheet.set("E1", "=PROMEDIO(A1:A3)");
        assertEquals(2, sheet.numberAt("B1"), 0.00001);
        assertEquals(0, sheet.numberAt("C1"), 0.00001);
        assertEquals(2, sheet.numberAt("D1"), 0.00001);
        assertEquals(2.0 / 3, sheet.numberAt("E1"), 0.00001);
    }

    @Test void rangeWithTextIsRejectedAndEarlierStateKept() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.set("A1", "TOTAL");
        assertThrows(IllegalArgumentException.class, () -> sheet.set("B1", "=SUMA(A1:A2)"));
        assertEquals("", sheet.original("B1"));
        assertEquals("TOTAL", sheet.original("A1"));
    }

    @Test void loadedFormulaErrorNamesLocation() throws Exception {
        Path path = Files.createTempFile("bad-cell", ".s2v");
        try {
            Files.writeString(path, "1;2\n3;4\n5;6;=1+(2", StandardCharsets.UTF_8);
            IOException error = assertThrows(IOException.class, () -> new SpreadsheetStorage().load(path));
            assertTrue(error.getMessage().contains("Line 3, cell C3"));
        } finally {
            Files.deleteIfExists(path);
        }
    }

    @Test void loadedCircularErrorIncludesLocation() throws Exception {
        Path path = Files.createTempFile("cyclic", ".s2v");
        try {
            Files.writeString(path, "=B1;=A1", StandardCharsets.UTF_8);
            IOException error = assertThrows(IOException.class, () -> new SpreadsheetStorage().load(path));
            assertTrue(error.getMessage().contains("Line 1, cell"));
        } finally {
            Files.deleteIfExists(path);
        }
    }

    @Test void menuRejectsBadAddressWithoutAskingForContent() {
        String input = "2\nZ0\n8\n";
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        new ConsoleMenu(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(output)).run();
        String text = output.toString();
        assertTrue(text.contains("Invalid cell address"));
        assertTrue(!text.contains("Content: "));
    }

    @Test void decimalDisplayIsReadable() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.set("A1", "=0.1+0.2");
        assertEquals("0.3", sheet.valueAsText("A1"));
        assertEquals(0.1 + 0.2, sheet.numberAt("A1"), 0.0);
    }

    @Test void longChainLoadsWithoutRecursiveOverflow() {
        Map<CellAddress, String> data = new HashMap<>();
        data.put(new CellAddress(1, 1), "1");
        for (int row = 2; row <= 2000; row++) {
            data.put(new CellAddress(row, 1), "=A" + (row - 1) + "+1");
        }
        Spreadsheet sheet = new Spreadsheet();
        sheet.replaceAll(data);
        assertEquals(2000, sheet.numberAt("A2000"), 0.00001);
    }
}
