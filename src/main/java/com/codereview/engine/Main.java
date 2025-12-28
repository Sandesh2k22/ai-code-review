package com.codereview.engine;

import com.codereview.engine.analyzer.RuleEngine;
import com.codereview.engine.parser.JavaASTParser;
import com.codereview.engine.model.Issue;
import com.github.javaparser.ast.CompilationUnit;

import java.io.File;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        File file = new File("src/main/resources/sample/SampleTest.java");

        JavaASTParser parser = new JavaASTParser();
        CompilationUnit cu = parser.parse(file);

        RuleEngine engine = new RuleEngine();
        List<Issue> issues = engine.execute(cu, file.getName());

//        System.out.println("Code Review Issues:");
//        issues.forEach(System.out::println);
        
        System.out.println("\n====== CODE REVIEW REPORT ======\n");

        if (issues.isEmpty()) {
            System.out.println("No code quality issues found 👍");
        } else {
            issues.forEach(issue -> System.out.println(issue));
        }

        System.out.println("\n================================");
    }
}
