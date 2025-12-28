package com.codereview.engine.rules;

import com.codereview.engine.model.Issue;
import com.codereview.engine.util.RuleConfig;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;

import java.util.ArrayList;
import java.util.List;

public class GodClassRule implements CodeRule {

    private static final int MAX_METHODS = RuleConfig.MAX_METHODS_PER_CLASS;

    @Override
    public List<Issue> apply(CompilationUnit cu, String fileName) {

        List<Issue> issues = new ArrayList<>();

        cu.findAll(ClassOrInterfaceDeclaration.class).forEach(clazz -> {
            int methodCount = clazz.getMethods().size();

            if (methodCount > MAX_METHODS) {
                issues.add(new Issue(
                        fileName,
                        clazz.getNameAsString(),
                        null,
                        "God Class",
                        "HIGH",
                        clazz.getBegin().map(p -> p.line).orElse(0)
                ));
            }
        });

        return issues;
    }
}
