package io.github.jelilio.temp;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.stmt.Statement;

public class Temp {
  public static void main(String[] args) {
    Statement statement = StaticJavaParser.parseStatement("int a = 0;");
    System.out.println(statement.isExpressionStmt());
  }
}
