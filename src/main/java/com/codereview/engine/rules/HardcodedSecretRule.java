package com.codereview.engine.rules;

import com.codereview.engine.model.Issue;
import com.codereview.engine.model.IssueType;
import com.codereview.engine.model.Severity;
import com.codereview.engine.util.AstUtils;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.AssignExpr;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.FieldAccessExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.expr.StringLiteralExpr;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Flags string literals assigned to variables/fields whose name suggests a
 * credential (password, secret, api key, token, …). A hardcoded secret is a
 * high-severity security issue: it leaks into version control and binaries.
 *
 * <p>Detection is name-based and deliberately conservative to keep false
 * positives low; it does not attempt entropy analysis.
 */
public class HardcodedSecretRule implements CodeRule {

    private static final Pattern SECRET_NAME = Pattern.compile(
            ".*(password|passwd|pwd|secret|api[_]?key|api[_]?secret|access[_]?key|"
                    + "private[_]?key|token|credential).*",
            Pattern.CASE_INSENSITIVE);

    @Override
    public List<Issue> apply(CompilationUnit cu, String fileName) {
        List<Issue> issues = new ArrayList<>();

        // Declarations: String password = "hunter2";
        cu.findAll(VariableDeclarator.class).forEach(decl -> {
            if (looksLikeSecret(decl.getNameAsString())) {
                decl.getInitializer()
                        .filter(this::isNonEmptyStringLiteral)
                        .ifPresent(init -> issues.add(build(decl, fileName)));
            }
        });

        // Assignments: this.apiKey = "abc123";
        cu.findAll(AssignExpr.class).forEach(assign -> {
            String target = targetName(assign.getTarget());
            if (target != null && looksLikeSecret(target) && isNonEmptyStringLiteral(assign.getValue())) {
                issues.add(build(assign, fileName));
            }
        });

        return issues;
    }

    private Issue build(Node node, String fileName) {
        return new Issue(
                fileName,
                AstUtils.enclosingClassName(node),
                AstUtils.enclosingMethodName(node),
                IssueType.HARDCODED_SECRET,
                Severity.HIGH,
                AstUtils.beginLine(node)
        );
    }

    private boolean looksLikeSecret(String name) {
        return SECRET_NAME.matcher(name).matches();
    }

    private boolean isNonEmptyStringLiteral(Expression expr) {
        return expr instanceof StringLiteralExpr sle && !sle.getValue().isBlank();
    }

    private String targetName(Expression target) {
        if (target instanceof NameExpr ne) {
            return ne.getNameAsString();
        }
        if (target instanceof FieldAccessExpr fae) {
            return fae.getNameAsString();
        }
        return null;
    }
}
