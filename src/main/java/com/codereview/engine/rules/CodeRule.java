package com.codereview.engine.rules;

import com.github.javaparser.ast.CompilationUnit;
import com.codereview.engine.model.Issue;

import java.util.List;

public interface CodeRule {
    List<Issue> apply(CompilationUnit cu, String fileName);
}
