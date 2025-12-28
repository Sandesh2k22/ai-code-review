package com.codereview.engine.analyzer;

import com.codereview.engine.model.Issue;
import com.codereview.engine.rules.CodeRule;
import com.codereview.engine.rules.GodClassRule;
import com.codereview.engine.rules.LongMethodRule;
import com.github.javaparser.ast.CompilationUnit;
import com.codereview.engine.rules.NestedLoopRule;


import java.util.ArrayList;
import java.util.List;

public class RuleEngine {

    private final List<CodeRule> rules;

    public RuleEngine() {
        rules = new ArrayList<>();
        rules.add(new LongMethodRule());
        rules.add(new GodClassRule());
        rules.add(new NestedLoopRule());
    }

    public List<Issue> execute(CompilationUnit cu, String fileName) {
        List<Issue> issues = new ArrayList<>();

        for (CodeRule rule : rules) {
            issues.addAll(rule.apply(cu, fileName));
        }
        return issues;
    }
}
