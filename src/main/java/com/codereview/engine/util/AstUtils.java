package com.codereview.engine.util;

import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;

/**
 * Small, side-effect-free helpers for working with JavaParser AST nodes.
 *
 * <p>These consolidate idioms that were previously duplicated across several
 * rules (line counting, resolving the enclosing class/method), giving a single
 * place to reason about {@code Optional}/range handling.
 */
public final class AstUtils {

    private AstUtils() {
        // utility class – no instances
    }

    /**
     * Number of source lines a node spans (inclusive), or {@code 0} if the node
     * has no position information (e.g. was synthesised).
     */
    public static int lineCount(Node node) {
        return node.getRange()
                .map(r -> r.end.line - r.begin.line + 1)
                .orElse(0);
    }

    /** 1-based line where the node begins, or {@code 0} if unknown. */
    public static int beginLine(Node node) {
        return node.getBegin().map(p -> p.line).orElse(0);
    }

    /** Simple name of the class/interface that lexically encloses the node. */
    public static String enclosingClassName(Node node) {
        return node.findAncestor(ClassOrInterfaceDeclaration.class)
                .map(ClassOrInterfaceDeclaration::getNameAsString)
                .orElse("Unknown");
    }

    /** Simple name of the method that lexically encloses the node, or {@code null}. */
    public static String enclosingMethodName(Node node) {
        return node.findAncestor(MethodDeclaration.class)
                .map(MethodDeclaration::getNameAsString)
                .orElse(null);
    }
}
