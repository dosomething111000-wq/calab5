package com.mjh.premiumcalculator;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;

public class MainActivity extends Activity {
    private TextView expressionView, resultView;
    private String expression = "";
    private final int bg = Color.rgb(16,21,34), panel = Color.rgb(27,35,52);
    private final int mint = Color.rgb(57,214,176), white = Color.WHITE;
    private final ArrayList<String> history = new ArrayList<>();

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        buildUi();
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(radius); return d;
    }
    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL); t.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        return t;
    }
    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL); root.setPadding(22,18,22,14);
        root.setBackgroundColor(bg);
        setContentView(root);

        TextView brand = text("MJH  •  CALCULATOR", 14, mint);
        brand.setTypeface(null, Typeface.BOLD);
        root.addView(brand, new LinearLayout.LayoutParams(-1,48));

        LinearLayout display = new LinearLayout(this);
        display.setOrientation(LinearLayout.VERTICAL); display.setGravity(Gravity.BOTTOM|Gravity.RIGHT);
        display.setPadding(20,18,20,22); display.setBackground(shape(panel,28));
        LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(-1,0,1);
        dp.setMargins(0,12,0,22); root.addView(display,dp);

        expressionView = text("",20,0xff9AA8BC);
        expressionView.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        display.addView(expressionView,new LinearLayout.LayoutParams(-1,50));
        resultView = text("0",46,white);
        resultView.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        resultView.setTypeface(null,Typeface.BOLD);
        display.addView(resultView,new LinearLayout.LayoutParams(-1,75));

        String[][] keys = {
            {"AC","⌫","%","÷"},
            {"7","8","9","×"},
            {"4","5","6","−"},
            {"1","2","3","+"},
            {"±","0",".","="}
        };
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4); grid.setRowCount(5);
        root.addView(grid,new LinearLayout.LayoutParams(-1,0,2.15f));
        for (String[] row:keys) for(String key:row) {
            Button b = new Button(this); b.setText(key); b.setTextSize(22);
            b.setAllCaps(false); b.setTextColor(white);
            int c = "÷×−+=".contains(key) ? 0xff176B60 :
                    ("AC⌫%".contains(key) ? 0xff344158 : 0xff222D42);
            if(key.equals("=")) c = mint;
            b.setTextColor(key.equals("=") ? bg : white);
            b.setTypeface(null,Typeface.BOLD); b.setBackground(shape(c,24));
            GridLayout.LayoutParams p = new GridLayout.LayoutParams();
            p.width=0; p.height=0; p.columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f);
            p.rowSpec=GridLayout.spec(GridLayout.UNDEFINED,1f);
            p.setMargins(5,5,5,5); grid.addView(b,p);
            b.setOnClickListener(v -> press(key));
        }
        TextView footer = text("Developed by MJH",12,0xff77869D);
        footer.setGravity(Gravity.CENTER);
        root.addView(footer,new LinearLayout.LayoutParams(-1,36));
    }

    private void press(String k) {
        if(k.equals("AC")) { expression=""; update(); return; }
        if(k.equals("⌫")) { if(!expression.isEmpty()) expression=expression.substring(0,expression.length()-1); update(); return; }
        if(k.equals("=")) {
            try {
                double v = evaluate(expression);
                String out = (Math.abs(v-Math.rint(v))<1e-10) ? String.valueOf((long)Math.rint(v)) : String.valueOf(v);
                expressionView.setText(expression+" =");
                resultView.setText(out); expression=out;
            } catch(Exception e) { resultView.setText("Error"); }
            return;
        }
        if(k.equals("±")) {
            if(!expression.isEmpty() && isNumeric(expression)) expression = expression.startsWith("-") ? expression.substring(1) : "-"+expression;
            update(); return;
        }
        if(k.equals("%")) { if(!expression.isEmpty() && isNumeric(expression)) expression=String.valueOf(Double.parseDouble(expression)/100.0); update(); return; }
        String token = k.equals("÷")?"/":k.equals("×")?"*":k.equals("−")?"-":k;
        if("+-*/".contains(token) && token.length()==1 && !expression.isEmpty()) {
            char last=expression.charAt(expression.length()-1);
            if("+-*/".indexOf(last)>=0) expression=expression.substring(0,expression.length()-1);
        }
        expression += token; update();
    }
    private void update() { expressionView.setText(expression); resultView.setText(expression.isEmpty()?"0":expression); }
    private boolean isNumeric(String s) { try { Double.parseDouble(s); return true; } catch(Exception e) { return false; } }

    // Recursive-descent evaluator with standard operator precedence.
    private double evaluate(String s) {
        if(s==null || s.trim().isEmpty()) throw new IllegalArgumentException();
        return new Parser(s).parse();
    }
    private static class Parser {
        final String s; int pos=0;
        Parser(String s){this.s=s.replace(" ","");}
        double parse(){double x=expr(); if(pos!=s.length()) throw new IllegalArgumentException(); return x;}
        double expr(){double x=term(); while(pos<s.length()){char c=s.charAt(pos); if(c=='+'||c=='-'){pos++; double y=term(); x=c=='+'?x+y:x-y;} else break;} return x;}
        double term(){double x=factor(); while(pos<s.length()){char c=s.charAt(pos); if(c=='*'||c=='/'){pos++; double y=factor(); if(c=='/'&&y==0) throw new ArithmeticException(); x=c=='*'?x*y:x/y;} else break;} return x;}
        double factor(){if(pos<s.length()&&(s.charAt(pos)=='+'||s.charAt(pos)=='-')){char c=s.charAt(pos++); double x=factor(); return c=='-'?-x:x;}
            int start=pos; while(pos<s.length()&&(Character.isDigit(s.charAt(pos))||s.charAt(pos)=='.'))pos++;
            if(start==pos) throw new IllegalArgumentException(); return Double.parseDouble(s.substring(start,pos));}
    }
}
