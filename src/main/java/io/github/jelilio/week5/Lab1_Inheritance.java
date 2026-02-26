package io.github.jelilio.week5;


import java.io.File;
import java.io.FileNotFoundException;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.visitor.VoidVisitor;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import com.github.javaparser.symbolsolver.JavaSymbolSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.CombinedTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.JavaParserTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.ReflectionTypeSolver;





public class Lab1_Inheritance {



  public static void main(String[] args) throws FileNotFoundException {


    //File project = new File("src/main/resources/junit-tests-master/src/main/java");
    File project = new File("src/main/resources/jhotdraw/jhotdraw7/src/main/java");
    //File project = new File("src/main/resources/source-code/AStar");
    //File project = new File("src/main/resources/custom");
System.out.println("start....");
    JavaParserTypeSolver javaParserTypeSolver= new JavaParserTypeSolver(project); //setting the whole project in Type Solver
    CombinedTypeSolver combinedSolver = new CombinedTypeSolver(); // it is always better to use combined type solver as there might be other information in futue to solve e.g., jar files..
    combinedSolver.add(new ReflectionTypeSolver());
    combinedSolver.add(javaParserTypeSolver);

    projectReader(project, combinedSolver);

  }


  public static void projectReader(File folder, CombinedTypeSolver solver) throws FileNotFoundException {

    for(File file: folder.listFiles()) {
      if(file.isDirectory()) {
        projectReader(file, solver);
      }
      else {
        if(file.getName().endsWith(".java")) {

          solverMethod(file, solver);

        }
      }
    }
  }



  public static void solverMethod(File file, CombinedTypeSolver combinedSolver) throws FileNotFoundException {


    JavaSymbolSolver symbolSolver = new JavaSymbolSolver(combinedSolver);
    StaticJavaParser.getConfiguration().setSymbolResolver(symbolSolver);


    CompilationUnit cu =	StaticJavaParser.parse(file);

    VoidVisitor<?> calls = new inhertieceSuper();
    calls.visit(cu, null);

  }

  static ClassOrInterfaceDeclaration superClass;
  static ClassOrInterfaceDeclaration inheritanceDetection (ClassOrInterfaceDeclaration cl, String type) {

    superClass = null;

    var nameAsString = cl.getNameAsString().trim();
    cl.resolve().getAncestors().forEach(sup -> {
      try {
        if(sup.getTypeDeclaration().get().asClass().toAst().isPresent()) {
          ClassOrInterfaceDeclaration superClaz = (ClassOrInterfaceDeclaration) sup.getTypeDeclaration().get().asClass().toAst().get();
          if((type == "Abstract" && superClaz.isAbstract()) || (type == "Interface" && superClaz.isInterface())) {
            superClass = superClaz;
          }
        }
      }
      catch(RuntimeException e) {

      }
    });

    return superClass;
  }


  static ClassOrInterfaceDeclaration inheritanceDetection (String caller, ClassOrInterfaceDeclaration cl, String type) {

    superClass = null;

    var nameAsString = cl.getNameAsString().trim();
    System.out.println("Subclass: " + nameAsString);
    System.out.println("Ancestors size: is: " + cl.resolve().getAncestors().size());
    cl.resolve().getAncestors().forEach(sup -> {
      try {
        if(sup.getTypeDeclaration().get().asClass().toAst().isPresent()) {
          ClassOrInterfaceDeclaration superClaz = (ClassOrInterfaceDeclaration) sup.getTypeDeclaration().get().asClass().toAst().get();
          if((type == "Abstract" && superClaz.isAbstract()) || (type == "Interface" && superClaz.isInterface())) {
            superClass = superClaz;
          }
        }
      }
      catch(Exception e) {
//        if(nameAsString.equals("MoveConstrainedAction")) {
//          e.printStackTrace();
//        }
//        e.printStackTrace();
//        System.out.println(e.getLocalizedMessage());

      }
    });

    return superClass;
  }


  static class inhertieceSuperTemp extends  VoidVisitorAdapter<Void> {
    int moreInterface = 0;
    public void visit(ClassOrInterfaceDeclaration cl, Void arg) {
      super.visit(cl, arg);
      try {
        if(!cl.isAbstract() && !cl.isInterface()) {
          ClassOrInterfaceDeclaration sup = inheritanceDetection(cl, "Abstract");
          if(sup != null) {
//            System.out.println("sup is NOT null");
//            System.out.println(cl.getFullyQualifiedName().get().toString());
//            System.out.println(sup.getFullyQualifiedName().get().toString());

            ClassOrInterfaceDeclaration sup1 = inheritanceDetection("second", sup, "Abstract");
            System.out.println("sup1 is: " + sup1);
            if(sup1 != null) {
              System.out.println("sup1 is NOT null: " + cl.getFullyQualifiedName());

              System.out.println(cl.getFullyQualifiedName().get().toString());
              System.out.println(sup.getFullyQualifiedName().get().toString());
              System.out.println(sup1.getFullyQualifiedName().get().toString());
              System.out.println();

            }

          }

        }
      }
      catch(RuntimeException e) {
//        e.printStackTrace();
      }
    }
  }

  static class inhertieceSuper extends  VoidVisitorAdapter<Void> {
    int moreInterface = 0;
    public void visit(ClassOrInterfaceDeclaration cl, Void arg) {
      super.visit(cl, arg);
      try {
        if(!cl.isAbstract() && !cl.isInterface()) {
          ClassOrInterfaceDeclaration sup = inheritanceDetection(cl, "Abstract");
          if(sup != null) {

            ClassOrInterfaceDeclaration sup1 = inheritanceDetection("second", sup, "Abstract");
            if(sup1 != null) {
              System.out.println(cl.getFullyQualifiedName().get().toString());
              System.out.println(sup.getFullyQualifiedName().get().toString());
              System.out.println(sup1.getFullyQualifiedName().get().toString());
              System.out.println();

            }

          }

        }
      }
      catch(RuntimeException e) {

      }
    }
  }






}

