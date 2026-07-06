package com.codereview.engine.rules;

import com.codereview.engine.model.Issue;
import com.codereview.engine.model.IssueType;
import com.codereview.engine.model.Severity;
import com.codereview.engine.util.AstUtils;
import com.codereview.engine.util.RuleConfig;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;

import java.util.ArrayList;
import java.util.List;

/** Flags methods whose body spans more source lines than the configured maximum. */
public class LongMethodRule implements CodeRule {

    private final int maxLines;

    public LongMethodRule(RuleConfig config) {
        this.maxLines = config.getMaxMethodLines();
    }

    @Override
    public List<Issue> apply(CompilationUnit cu, String fileName) {
        List<Issue> issues = new ArrayList<>();

        cu.findAll(MethodDeclaration.class).forEach(method -> {
            if (AstUtils.lineCount(method) > maxLines) {
                issues.add(new Issue(
                        fileName,
                        AstUtils.enclosingClassName(method),
                        method.getNameAsString(),
                        IssueType.LONG_METHOD,
                        Severity.MEDIUM,
                        AstUtils.beginLine(method)
                ));
            }
        });

        return issues;
    }
}
