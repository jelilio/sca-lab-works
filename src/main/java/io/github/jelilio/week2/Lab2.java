package io.github.jelilio.week2;

import java.awt.Color;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import javax.imageio.ImageIO;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.visitor.VoidVisitor;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;

public class Lab2 {
  static Map<Integer, Integer> classMethodCounts = new HashMap<>();

  public static void main(String[] args) {
    task1();
  }

  private static void task1() {
    for (int i=0; i<16; i++) {
      classMethodCounts.put(i, 0);
    }

    File file = new File("src/main/resources/jhotdraw");

    try {
      recursiveClassMethodIdentification(file);
      drawing1();
    } catch(IOException e) {
      e.printStackTrace();
    }
  }

  private static void recursiveClassMethodIdentification(File folder) throws FileNotFoundException {
    for (File file : Objects.requireNonNull(folder.listFiles())) {
      if (file.isDirectory()) {
        recursiveClassMethodIdentification(file);
      } else {
        if (file.getName().endsWith(".java")) {
          System.out.println(file.getName());
          VoidVisitor<?> mths = new MethodIdentification();
          CompilationUnit cu = StaticJavaParser.parse(file);
          mths.visit(cu, null);
        }
      }
    }
  }

  static class MethodIdentification extends VoidVisitorAdapter<Void> {
    public void visit(ClassOrInterfaceDeclaration claz, Void arg) {
      super.visit(claz, arg);
      int methodNum = claz.getMethods().size();
      if (methodNum < 16) {
        int upgrade = classMethodCounts.get(methodNum) + 1;
        classMethodCounts.put(methodNum, upgrade);
      }
    }
  }

  public static void drawing1() throws IOException {
    DefaultCategoryDataset dataset = new DefaultCategoryDataset();

    for (Entry<Integer, Integer> entry : classMethodCounts.entrySet()) {
      dataset.setValue(entry.getValue(), "Population of classes with 15 or less than 15 methods",
          "" + entry.getKey()); // Each bar gets an individual labal.
    }

    BarRenderer myBar = new BarRenderer();

    Color color = new Color(79, 129, 189); // you can change the color of bars here
    myBar.setSeriesPaint(0, color);
    myBar.setMaximumBarWidth(0.01); // you can change the width of the bars here.
    CategoryAxis xAxis = new CategoryAxis("Number of Methods in a Class"); // X axis label
    NumberAxis yAxis = new NumberAxis("Number of Classes"); // Y axis labeles
    CategoryPlot plot = new CategoryPlot(dataset, xAxis, yAxis, myBar);

    JFreeChart bars = new JFreeChart(plot);
    ImageIO.write(bars.createBufferedImage(1000, 500), "png", new File("myBar1.png")); // the bar is saved.

  }

  public static void task2() {

    File file = new File("src/main/resources/jhotdraw");

    try {
      recursiveClassFieldIdentification(file);

    } catch (FileNotFoundException e) {

      e.printStackTrace();
    } catch (IOException e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
  }

  public static void recursiveClassFieldIdentification(File folder) throws FileNotFoundException {

    for (File file : folder.listFiles()) {
      if (file.isDirectory()) {
        recursiveClassFieldIdentification(file);
      } else {
        if (file.getName().endsWith(".java")) {
          classFieldIdentification(file);
        }
      }
    }
  }

  public static void classFieldIdentification(File file) throws FileNotFoundException {
    CompilationUnit cu = StaticJavaParser.parse(file);

    cu.findAll(ClassOrInterfaceDeclaration.class).forEach(cl -> {

      int VarNumberPerClass = cl.getFields().size();
      int MethodNumberPerClass = cl.getMethods().size();

      if (VarNumberPerClass > 10 & MethodNumberPerClass > 10) {

        System.out.println(cl.getNameAsString());
      }
    });

  }
}
