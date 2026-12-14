package com.codereview.engine.parser;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;

import java.io.File;
import java.io.FileNotFoundException;

public class JavaASTParser {

    public CompilationUnit parse(File file) {
        try {
            return StaticJavaParser.parse(file);
        } catch (FileNotFoundException e) {
            throw new RuntimeException("Java file not found: " + file.getAbsolutePath());
        }
    }

    public CompilationUnit parse(String source) {
        ParseResult<CompilationUnit> result = new JavaParser().parse(source);
        return result.getResult()
                .filter(cu -> result.isSuccessful())
                .orElseThrow(() -> new SourceParseException(
                        "Invalid Java source: " + result.getProblems()));
    }
}
