package com.codereview.engine.rules;

import com.codereview.engine.model.Issue;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.codereview.engine.util.RuleConfig;

import java.util.ArrayList;
import java.util.List;

public class LongMethodRule implements CodeRule {

    private static final int MAX_LINES = RuleConfig.MAX_METHOD_LINES; // keep low for testing

    @Override
    public List<Issue> apply(CompilationUnit cu, String fileName) {
        List<Issue> issues = new ArrayList<>();

        cu.findAll(MethodDeclaration.class).forEach(method -> {
            int lines = method.getRange()
                    .map(r -> r.end.line - r.begin.line + 1)
                    .orElse(0);

            if (lines > MAX_LINES) {
                issues.add(new Issue(
                        fileName,
                        method.findAncestor(
                                com.github.javaparser.ast.body.ClassOrInterfaceDeclaration.class
                        ).map(c -> c.getNameAsString()).orElse("Unknown"),
                        method.getNameAsString(),
                        "Long Method",
                        "MEDIUM",
                        method.getBegin().map(p -> p.line).orElse(0)
                ));
            }
        });

        return issues;
    }
}
