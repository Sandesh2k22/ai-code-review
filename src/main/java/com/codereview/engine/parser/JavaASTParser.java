package com.codereview.engine.parser;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;

import java.io.File;
import java.io.FileNotFoundException;

/**
 * Parses Java source into a {@link CompilationUnit}.
 *
 * <p>The {@link #parse(String)} overload is safe to call from multiple threads
 * (each call uses its own {@link JavaParser} instance), making it suitable for
 * request-scoped use in a web service.
 */
public class JavaASTParser {

    /** Parses a source file. Intended for single-threaded CLI use. */
    public CompilationUnit parse(File file) {
        try {
            return StaticJavaParser.parse(file);
        } catch (FileNotFoundException e) {
            throw new RuntimeException("Java file not found: " + file.getAbsolutePath());
        }
    }

    /** Parses a source string. Thread-safe; throws {@link SourceParseException} on invalid input. */
    public CompilationUnit parse(String source) {
        ParseResult<CompilationUnit> result = new JavaParser().parse(source);
        return result.getResult()
                .filter(cu -> result.isSuccessful())
                .orElseThrow(() -> new SourceParseException(
                        "Invalid Java source: " + result.getProblems()));
    }
}
