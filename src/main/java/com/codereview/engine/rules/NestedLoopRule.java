package com.codereview.engine.rules;

import com.codereview.engine.model.Issue;
import com.codereview.engine.model.IssueType;
import com.codereview.engine.model.Severity;
import com.codereview.engine.util.AstUtils;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.stmt.DoStmt;
import com.github.javaparser.ast.stmt.ForEachStmt;
import com.github.javaparser.ast.stmt.ForStmt;
import com.github.javaparser.ast.stmt.WhileStmt;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Flags methods that contain a loop nested inside another loop (an indicator of
 * quadratic-or-worse complexity). Covers {@code for}, enhanced-{@code for},
 * {@code while} and {@code do-while}.
 */
public class NestedLoopRule implements CodeRule {

    @Override
    public List<Issue> apply(CompilationUnit cu, String fileName) {
        List<Issue> issues = new ArrayList<>();

        cu.findAll(MethodDeclaration.class).forEach(method -> {
            boolean hasNestedLoop = collectLoops(method).stream()
                    .anyMatch(loop -> hasEnclosingLoop(loop, method));

            if (hasNestedLoop) {
                issues.add(new Issue(
                        fileName,
                        AstUtils.enclosingClassName(method),
                        method.getNameAsString(),
                        IssueType.NESTED_LOOP,
                        Severity.HIGH,
                        AstUtils.beginLine(method)
                ));
            }
        });

        return issues;
    }

    /** Every loop statement (for, for-each, while, do-while) inside the method. */
    private List<Node> collectLoops(MethodDeclaration method) {
        List<Node> loops = new ArrayList<>();
        loops.addAll(method.findAll(ForStmt.class));
        loops.addAll(method.findAll(ForEachStmt.class));
        loops.addAll(method.findAll(WhileStmt.class));
        loops.addAll(method.findAll(DoStmt.class));
        return loops;
    }

    /**
     * Walks up from {@code loop} (excluding itself) to {@code boundary},
     * returning {@code true} if any ancestor within the method is also a loop.
     */
    private boolean hasEnclosingLoop(Node loop, MethodDeclaration boundary) {
        Optional<Node> current = loop.getParentNode();
        while (current.isPresent() && current.get() != boundary) {
            if (isLoop(current.get())) {
                return true;
            }
            current = current.get().getParentNode();
        }
        return false;
    }

    private boolean isLoop(Node node) {
        return node instanceof ForStmt
                || node instanceof ForEachStmt
                || node instanceof WhileStmt
                || node instanceof DoStmt;
    }
}
