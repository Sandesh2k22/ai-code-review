package com.codereview.engine.rules;

import com.codereview.engine.TestSupport;
import com.codereview.engine.model.Issue;
import com.codereview.engine.model.IssueType;
import com.codereview.engine.util.RuleConfig;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LongMethodRuleTest {

    // Threshold of 3 lines keeps the fixtures small.
    private final LongMethodRule rule = new LongMethodRule(new RuleConfig(3, 20, 2));

    private List<Issue> run(String src) {
        return rule.apply(TestSupport.parse(src), "T.java");
    }

    @Test
    void shortMethodIsNotFlagged() {
        assertTrue(run("class T { int a(){ return 1; } }").isEmpty());
    }

    @Test
    void longMethodIsFlagged() {
        String src = "class T { void big(){\n int a=1;\n int b=2;\n int c=3;\n int d=4;\n } }";
        List<Issue> issues = run(src);
        assertEquals(1, issues.size());
        assertEquals(IssueType.LONG_METHOD, issues.get(0).getType());
        assertEquals("big", issues.get(0).getMethodName());
    }
}
