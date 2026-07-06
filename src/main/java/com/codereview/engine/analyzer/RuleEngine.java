package com.codereview.engine.analyzer;

import com.codereview.engine.model.Issue;
import com.codereview.engine.rules.CodeRule;
import com.codereview.engine.rules.EmptyCatchBlockRule;
import com.codereview.engine.rules.GodClassRule;
import com.codereview.engine.rules.HardcodedSecretRule;
import com.codereview.engine.rules.LongMethodRule;
import com.codereview.engine.rules.MagicNumberRule;
import com.codereview.engine.rules.NestedLoopRule;
import com.codereview.engine.util.RuleConfig;
import com.github.javaparser.ast.CompilationUnit;

import java.util.ArrayList;
import java.util.List;

/**
 * Applies the full set of registered {@link CodeRule}s to a parsed compilation
 * unit and aggregates their findings.
 */
public class RuleEngine {

    private final List<CodeRule> rules;

    /** Builds an engine using configuration loaded from the classpath. */
    public RuleEngine() {
        this(RuleConfig.load());
    }

    /** Builds an engine with an explicit configuration (useful for tests). */
    public RuleEngine(RuleConfig config) {
        this.rules = defaultRules(config);
    }

    /** Builds an engine with a caller-supplied rule set. */
    public RuleEngine(List<CodeRule> rules) {
        this.rules = new ArrayList<>(rules);
    }

    private static List<CodeRule> defaultRules(RuleConfig config) {
        List<CodeRule> rules = new ArrayList<>();
        rules.add(new LongMethodRule(config));
        rules.add(new GodClassRule(config));
        rules.add(new NestedLoopRule());
        rules.add(new EmptyCatchBlockRule());
        rules.add(new MagicNumberRule(config));
        rules.add(new HardcodedSecretRule());
        return rules;
    }

    public List<Issue> execute(CompilationUnit cu, String fileName) {
        List<Issue> issues = new ArrayList<>();
        for (CodeRule rule : rules) {
            issues.addAll(rule.apply(cu, fileName));
        }
        return issues;
    }
}
