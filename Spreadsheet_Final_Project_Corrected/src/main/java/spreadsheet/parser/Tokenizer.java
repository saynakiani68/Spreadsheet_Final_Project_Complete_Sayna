package spreadsheet.parser;
import spreadsheet.model.CellAddress;
import java.util.*;
import java.util.regex.*;
/** Splits a formula into tokens before Shunting Yard parsing. */
public final class Tokenizer {
    private static final Pattern NUMBER = Pattern.compile("(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)(?:[eE][+-]?[0-9]+)?");
    public List<Token> tokenize(String formula) {
        if (formula == null) throw new IllegalArgumentException("Null formula");
        String input=formula.startsWith("=")?formula.substring(1):formula;
        List<Token> out=new ArrayList<>();
        int i=0;
        while(i<input.length()) {
            char ch=input.charAt(i);
            if(Character.isWhitespace(ch)){i++;continue;}
            if(Character.isDigit(ch)||ch=='.') {
                Matcher m=NUMBER.matcher(input);m.region(i,input.length());
                if(!m.lookingAt()) throw new IllegalArgumentException("Bad number at "+i);
                out.add(new Token(Token.Kind.NUMBER,m.group()));i=m.end();continue;
            }
            if(Character.isLetter(ch)) {
                int start=i;
                while(i<input.length() && Character.isLetter(input.charAt(i))) i++;
                int letterEnd=i;
                while(i<input.length() && Character.isDigit(input.charAt(i))) i++;
                String word=input.substring(start,i);
                if(i>letterEnd) {
                    CellAddress.parse(word);
                    int j=i;
                    if(j<input.length() && input.charAt(j)==':') {
                        j++;int rs=j;
                        while(j<input.length() && Character.isLetter(input.charAt(j)))j++;
                        int re=j;
                        while(j<input.length() && Character.isDigit(input.charAt(j)))j++;
                        if(j==re) throw new IllegalArgumentException("Invalid range end");
                        String end=input.substring(rs,j);CellAddress.parse(end);
                        out.add(new Token(Token.Kind.RANGE,word+":"+end));i=j;
                    } else out.add(new Token(Token.Kind.REFERENCE,word));
                } else out.add(new Token(Token.Kind.FUNCTION,word));
                continue;
            }
            Token.Kind kind=switch(ch) {
                case '+','-','*','/' -> Token.Kind.OPERATOR;
                case '(' -> Token.Kind.LEFT;
                case ')' -> Token.Kind.RIGHT;
                case ';' -> Token.Kind.SEPARATOR;
                default -> throw new IllegalArgumentException("Unexpected character '"+ch+"' at "+i);
            };
            out.add(new Token(kind,Character.toString(ch)));i++;
        }
        return out;
    }
}
