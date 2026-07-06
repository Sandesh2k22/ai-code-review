package com.codereview.engine;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;

/** Shared helpers for parsing inline Java snippets in tests. */
public final class TestSupport {

    private TestSupport() {
    }

    /** Parses a Java source string into a {@link CompilationUnit}. */
    public static CompilationUnit parse(String source) {
        return StaticJavaParser.parse(source);
    }
}
