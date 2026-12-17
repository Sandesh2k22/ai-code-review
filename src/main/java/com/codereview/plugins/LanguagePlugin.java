package com.codereview.plugins;

import com.codereview.engine.model.Issue;
import com.github.javaparser.ast.CompilationUnit;

import java.io.File;
import java.util.List;

public interface LanguagePlugin {

    String getLanguage();

    String[] getFileExtensions();

    boolean supports(String fileName);

    List<Issue> analyze(File file);

    default Object parse(File file) {
        return null;
    }
}
