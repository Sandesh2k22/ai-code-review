package com.codereview.engine.analyzer;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;

public class ClassMethodAnalyzer {

    public void analyze(CompilationUnit cu) {

        cu.findAll(ClassOrInterfaceDeclaration.class)
          .forEach(clazz -> {
              System.out.println("Class Found: " + clazz.getName());

              for (MethodDeclaration method : clazz.getMethods()) {
                  System.out.println("  Method: " + method.getName()
                          + " | Lines: "
                          + method.getRange()
                                  .map(r -> r.end.line - r.begin.line + 1)
                                  .orElse(0));
              }
          });
    }
}
