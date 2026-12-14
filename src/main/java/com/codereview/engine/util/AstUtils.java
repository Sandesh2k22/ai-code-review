package com.codereview.engine.util;

import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;

public final class AstUtils {

    private AstUtils() {
    }

    public static int lineCount(Node node) {
        return node.getRange()
                .map(r -> r.end.line - r.begin.line + 1)
                .orElse(0);
    }

    public static int beginLine(Node node) {
        return node.getBegin().map(p -> p.line).orElse(0);
    }

    public static String enclosingClassName(Node node) {
        return node.findAncestor(ClassOrInterfaceDeclaration.class)
                .map(ClassOrInterfaceDeclaration::getNameAsString)
                .orElse("Unknown");
    }

    public static String enclosingMethodName(Node node) {
        return node.findAncestor(MethodDeclaration.class)
                .map(MethodDeclaration::getNameAsString)
                .orElse(null);
    }
}
