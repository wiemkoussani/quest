package com.africinvest.utils;

public class ExpressionParser {

  private int pos = -1, ch;
  private String str;


  public static double eval(final String str) {
    return new ExpressionParser().evaluation(str);
  }

  private double evaluation(final String str) {
    this.str = str;
    return parse();
  }

  private void nextChar() {
    ch = (++pos < str.length()) ? str.charAt(pos) : -1;
  }

  private boolean eat(int charToEat) {
    while (ch == ' ') {
      nextChar();
    }
    if (ch == charToEat) {
      nextChar();
      return true;
    }
    return false;
  }

  private double parse() {
    nextChar();
    double x = parseExpression();
    if (pos < str.length()) {
      throw new RuntimeException("Unexpected: " + (char) ch);
    }
    return x;
  }

  // Grammar:
  // expression = term | expression `+` term | expression `-` term
  // term = factor | term `*` factor | term `/` factor
  // factor = `+` factor | `-` factor | `(` expression `)`
  // | number | functionName factor | factor `^` factor

  private double parseExpression() {
    double x = parseTerm();
    for (; ; ) {
      if (eat('+')) {
        x += parseTerm(); // addition
      } else if (eat('-')) {
        x -= parseTerm(); // subtraction
      } else {
        return x;
      }
    }
  }

  private double parseTerm() {
    double x = parseFactor();
    for (; ; ) {
      if (eat('*')) {
        x *= parseFactor(); // multiplication
      } else if (eat('/')) {
        x /= parseFactor(); // division
      } else {
        return x;
      }
    }
  }

  private double parseFactor() {
    if (eat('+')) {
      return parseFactor(); // unary plus
    }
    if (eat('-')) {
      return -parseFactor(); // unary minus
    }

    double x;
    int startPos = pos;
    if (eat('(')) { // parentheses
      x = parseExpression();
      eat(')');
    } else if ((ch >= '0' && ch <= '9') || ch == '.') { // numbers
      while ((ch >= '0' && ch <= '9') || ch == '.') {
        nextChar();
      }
      x = Double.parseDouble(str.substring(startPos, pos));
    } else if (ch >= 'a' && ch <= 'z') { // functions
      while (ch >= 'a' && ch <= 'z') {
        nextChar();
      }
      String func = str.substring(startPos, pos);
      x = parseFactor();
      if (func.equals("sqrt")) {
        x = Math.sqrt(x);
      } else if (func.equals("sin")) {
        x = Math.sin(Math.toRadians(x));
      } else if (func.equals("cos")) {
        x = Math.cos(Math.toRadians(x));
      } else if (func.equals("tan")) {
        x = Math.tan(Math.toRadians(x));
      } else {
        throw new RuntimeException("Unknown function: " + func);
      }
    } else {
      throw new RuntimeException("Unexpected: " + (char) ch);
    }

    if (eat('^')) {
      x = Math.pow(x, parseFactor()); // exponentiation
    }

    return x;
  }

}
