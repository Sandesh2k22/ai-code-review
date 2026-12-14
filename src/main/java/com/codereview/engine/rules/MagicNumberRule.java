package com.codereview.engine.rules;

import com.codereview.engine.model.Issue;
import com.codereview.engine.model.IssueType;
import com.codereview.engine.model.Severity;
import com.codereview.engine.util.AstUtils;
import com.codereview.engine.util.RuleConfig;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.DoubleLiteralExpr;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.IntegerLiteralExpr;
import com.github.javaparser.ast.expr.LongLiteralExpr;

import java.util.ArrayList;
import java.util.List;

public class MagicNumberRule implements CodeRule {

    private final long maxAbs;

    public MagicNumberRule(RuleConfig config) {
        this.maxAbs = config.getMagicNumberMaxAbs();
    }

    @Override
    public List<Issue> apply(CompilationUnit cu, String fileName) {
        List<Issue> issues = new ArrayList<>();

        cu.findAll(IntegerLiteralExpr.class).forEach(lit ->
                maybeReport(lit, lit.asNumber().longValue(), fileName, issues));
        cu.findAll(LongLiteralExpr.class).forEach(lit ->
                maybeReport(lit, lit.asNumber().longValue(), fileName, issues));
        cu.findAll(DoubleLiteralExpr.class).forEach(lit ->
                maybeReportDouble(lit, lit.asDouble(), fileName, issues));

        return issues;
    }

    private void maybeReport(Expression literal, long value, String fileName, List<Issue> issues) {
        String method = AstUtils.enclosingMethodName(literal);
        if (method == null) {
            return;
        }
        if (Math.abs(value) <= maxAbs) {
            return;
        }
        issues.add(new Issue(
                fileName,
                AstUtils.enclosingClassName(literal),
                method,
                IssueType.MAGIC_NUMBER,
                Severity.LOW,
                AstUtils.beginLine(literal)
        ));
    }

    private void maybeReportDouble(Expression literal, double value, String fileName, List<Issue> issues) {
        String method = AstUtils.enclosingMethodName(literal);
        if (method == null) {
            return;
        }
        if (Math.abs(value) <= maxAbs) {
            return;
        }
        issues.add(new Issue(
                fileName,
                AstUtils.enclosingClassName(literal),
                method,
                IssueType.MAGIC_NUMBER,
                Severity.LOW,
                AstUtils.beginLine(literal)
        ));
    }
}
