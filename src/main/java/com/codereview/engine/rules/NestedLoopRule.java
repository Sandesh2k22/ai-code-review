package com.codereview.engine.rules;

import com.codereview.engine.model.Issue;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.stmt.ForStmt;
import com.github.javaparser.ast.stmt.WhileStmt;

import java.util.ArrayList;
import java.util.List;

public class NestedLoopRule implements CodeRule {

    @Override
    public List<Issue> apply(CompilationUnit cu, String fileName) {

        List<Issue> issues = new ArrayList<>();

        cu.findAll(MethodDeclaration.class).forEach(method -> {

            boolean hasNestedLoop = false;

            // Find all loops in method
            List<ForStmt> forLoops = method.findAll(ForStmt.class);
            List<WhileStmt> whileLoops = method.findAll(WhileStmt.class);

            for (ForStmt loop : forLoops) {
                if (!loop.findAll(ForStmt.class).isEmpty()
                        || !loop.findAll(WhileStmt.class).isEmpty()) {
                    hasNestedLoop = true;
                }
            }

            for (WhileStmt loop : whileLoops) {
                if (!loop.findAll(ForStmt.class).isEmpty()
                        || !loop.findAll(WhileStmt.class).isEmpty()) {
                    hasNestedLoop = true;
                }
            }

            if (hasNestedLoop) {
                issues.add(new Issue(
                        fileName,
                        method.findAncestor(
                                com.github.javaparser.ast.body.ClassOrInterfaceDeclaration.class
                        ).map(c -> c.getNameAsString()).orElse("Unknown"),
                        method.getNameAsString(),
                        "Nested Loop Detected",
                        "HIGH",
                        method.getBegin().map(p -> p.line).orElse(0)
                ));
            }
        });

        return issues;
    }
}
