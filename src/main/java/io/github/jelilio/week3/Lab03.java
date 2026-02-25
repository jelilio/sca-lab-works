package io.github.jelilio.week3;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import javax.imageio.ImageIO;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.data.general.DefaultPieDataset;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Modifier.Keyword;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.visitor.VoidVisitor;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import com.github.javaparser.resolution.declarations.ResolvedClassDeclaration;
import com.github.javaparser.resolution.types.ResolvedReferenceType;
import com.github.javaparser.symbolsolver.JavaSymbolSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.CombinedTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.JavaParserTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.ReflectionTypeSolver;

public class Lab03 {
  static int staticTostatic = 0;
  static HashMap<String, Integer> dependeciesMethod = new HashMap<String, Integer>();
  static HashMap<String, Integer> dependeciesInhr = new HashMap<String, Integer>();

  public static void main(String[] args) throws IOException {
    File project = new File("src/main/resources/jhotdraw/JHotDraw6/src/main/java");

    JavaParserTypeSolver javaParserTypeSolver = new JavaParserTypeSolver(project); // setting the whole project in
    // Type Solver
    CombinedTypeSolver combinedSolver = new CombinedTypeSolver(); // it is always better to use combined type solver
    // as there might be other information in futue
    // to solve e.g., jar files..

    combinedSolver.add(new ReflectionTypeSolver());
    combinedSolver.add(javaParserTypeSolver);

    projectReader(project, combinedSolver);
    drawingPie(dependeciesInhr);
    System.out.println(dependeciesInhr);
//     drawingPie(dependeciesMethod);
//    System.out.println(dependeciesMethod);
    System.out.println("Finish");
  }

  public static void projectReader(File folder, CombinedTypeSolver solver) throws FileNotFoundException {

    for (File file : folder.listFiles()) {
      if (file.isDirectory()) {
        projectReader(file, solver);
      } else {
        if (file.getName().endsWith(".java")) {

          JavaSymbolSolver symbolSolver = new JavaSymbolSolver(solver);
          StaticJavaParser.getParserConfiguration().setSymbolResolver(symbolSolver);

          VoidVisitor<?> claz = new ClassInhert();
//          VoidVisitor<?> claz = new MethodCalls();
          CompilationUnit cu = StaticJavaParser.parse(file);
          claz.visit(cu, null);

        }
      }
    }
  }

  static class MethodCalls extends VoidVisitorAdapter<Void> {

    public void visit(MethodDeclaration caller, Void arg) {
      super.visit(caller, arg);
      try {
        if (caller.hasModifier(Keyword.STATIC)) {
          caller.findAll(MethodCallExpr.class).forEach(callee -> {
            if (callee.resolve().isStatic()) {

              // Class container of Caller method
              ClassOrInterfaceDeclaration callerParent = caller
                  .findAncestor(ClassOrInterfaceDeclaration.class).get();

              if (callee.resolve().toAst().isPresent()) {

                ClassOrInterfaceDeclaration calleeParent = callee.resolve().toAst().get()
                    .findAncestor(ClassOrInterfaceDeclaration.class).get();

                if (callerParent != calleeParent) {

                  System.out.println(
                      callerParent.getNameAsString() + " -> " + calleeParent.getNameAsString());



                  String key = callerParent.getNameAsString() + " -> " + calleeParent.getNameAsString();

                  dependeciesMethod.merge(key, 1, Integer::sum);


                }
              }
            }
          });
        }
      } catch (Exception e) {
        // handle the exception
      }

    }

  }

  static class ClassInhert extends VoidVisitorAdapter<Void> {

    public void visit(ClassOrInterfaceDeclaration claz, Void arg) {
      super.visit(claz, arg);
      try {
        if (claz.resolve().isClass()) { // note this line ensures that selected classes are not interfaces...
          ResolvedClassDeclaration solvedClass = (ResolvedClassDeclaration) claz.resolve();
          int sup = 0;

          for (ResolvedReferenceType superCls : solvedClass.getAllSuperClasses()) {
            if (superCls.getTypeDeclaration().get().asClass().toAst().isPresent()) {

              sup++;
              System.out.println(claz.getNameAsString() + "\t" + superCls.describe());
            }
          }

          if (sup > 2)
            dependeciesInhr.put(claz.getNameAsString(), sup);

        }
      } catch (Exception e) {

      }
    }
  }

  public static void drawingPie(HashMap dependecies) throws IOException {

    DefaultPieDataset dataset = new DefaultPieDataset();

    dependecies.forEach((a, b) -> {
      dataset.setValue(a + "", (Number) b);
    });

    JFreeChart chart = ChartFactory.createPieChart("Class 	", // chart title
        dataset, // data
        true, // include legend
        true, true);

    ImageIO.write(chart.createBufferedImage(1000, 500), "png", new File("pie.png")); // the pie is saved.
  }

}
