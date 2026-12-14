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

public class NestedLoopRule implements CodeRule {

    @Override
    public List<Issue> apply(CompilationUnit cu, String fileName) {
        List<Issue> issues = new ArrayList<>();

        cu.findAll(MethodDeclaration.class).forEach(method -> {
            List<Node> loops = collectLoops(method);
            loops.stream()
                    .filter(loop -> hasEnclosingLoop(loop, method))
                    .forEach(loop -> issues.add(new Issue(
                            fileName,
                            AstUtils.enclosingClassName(method),
                            method.getNameAsString(),
                            IssueType.NESTED_LOOP,
                            Severity.HIGH,
                            AstUtils.beginLine(loop)
                    )));
        });

        return issues;
    }

    private List<Node> collectLoops(MethodDeclaration method) {
        List<Node> loops = new ArrayList<>();
        loops.addAll(method.findAll(ForStmt.class));
        loops.addAll(method.findAll(ForEachStmt.class));
        loops.addAll(method.findAll(WhileStmt.class));
        loops.addAll(method.findAll(DoStmt.class));
        return loops;
    }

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
