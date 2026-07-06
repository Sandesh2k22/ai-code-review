package com.codereview.engine.rules;

import com.codereview.engine.TestSupport;
import com.codereview.engine.model.Issue;
import com.codereview.engine.model.IssueType;
import com.codereview.engine.util.RuleConfig;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GodClassRuleTest {

    // Max of 2 methods per class.
    private final GodClassRule rule = new GodClassRule(new RuleConfig(40, 2, 2));

    private List<Issue> run(String src) {
        return rule.apply(TestSupport.parse(src), "T.java");
    }

    @Test
    void smallClassIsNotFlagged() {
        assertTrue(run("class T { void a(){} void b(){} }").isEmpty());
    }

    @Test
    void classWithTooManyMethodsIsFlagged() {
        List<Issue> issues = run("class T { void a(){} void b(){} void c(){} }");
        assertEquals(1, issues.size());
        assertEquals(IssueType.GOD_CLASS, issues.get(0).getType());
        assertEquals("T", issues.get(0).getClassName());
    }
}
