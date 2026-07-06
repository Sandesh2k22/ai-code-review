package com.codereview.engine.rules;

import com.codereview.engine.model.Issue;
import com.codereview.engine.model.IssueType;
import com.codereview.engine.model.Severity;
import com.codereview.engine.util.AstUtils;
import com.codereview.engine.util.RuleConfig;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;

import java.util.ArrayList;
import java.util.List;

/** Flags classes that declare more methods than the configured maximum. */
public class GodClassRule implements CodeRule {

    private final int maxMethods;

    public GodClassRule(RuleConfig config) {
        this.maxMethods = config.getMaxMethodsPerClass();
    }

    @Override
    public List<Issue> apply(CompilationUnit cu, String fileName) {
        List<Issue> issues = new ArrayList<>();

        cu.findAll(ClassOrInterfaceDeclaration.class).forEach(clazz -> {
            if (clazz.getMethods().size() > maxMethods) {
                issues.add(new Issue(
                        fileName,
                        clazz.getNameAsString(),
                        null,
                        IssueType.GOD_CLASS,
                        Severity.HIGH,
                        AstUtils.beginLine(clazz)
                ));
            }
        });

        return issues;
    }
}
