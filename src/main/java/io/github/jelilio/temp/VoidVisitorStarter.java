package io.github.jelilio.temp;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.visitor.VoidVisitor;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class VoidVisitorStarter {
  private static final String FILE_PATH = "src/main/resources/javaparser/src/main/java/org/javaparser/samples/ReversePolishNotation.java";

  public static void main(String[] args) throws IOException {
    CompilationUnit cu = StaticJavaParser.parse(Files.newInputStream(Paths.get(FILE_PATH)));

    VoidVisitor<Void> methodNamePrinter = new MethodNamePrinter();
    methodNamePrinter.visit(cu, null);

    VoidVisitor<List<String>> methodCollector = new MethodNameCollector();
    List<String> collection = new ArrayList<>();
    methodCollector.visit(cu, collection);
    collection.forEach(System.out::println);
  }

  private static class MethodNamePrinter extends VoidVisitorAdapter<Void> {
    @Override
    public void visit(MethodDeclaration n, Void arg) {
      super.visit(n, arg);
      System.out.println("Method name: " + n.getNameAsString());
    }
  }

  private static class MethodNameCollector extends VoidVisitorAdapter<List<String>> {
    public void visit(MethodDeclaration n, List<String> arg) {
      super.visit(n, arg);
      arg.add(n.getNameAsString());
    }
  }
}
