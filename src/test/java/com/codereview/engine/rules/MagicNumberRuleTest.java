package com.codereview.engine.rules;

import com.codereview.engine.TestSupport;
import com.codereview.engine.model.Issue;
import com.codereview.engine.model.IssueType;
import com.codereview.engine.util.RuleConfig;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MagicNumberRuleTest {

    private final MagicNumberRule rule = new MagicNumberRule(RuleConfig.defaults());

    private List<Issue> run(String src) {
        return rule.apply(TestSupport.parse(src), "T.java");
    }

    @Test
    void magicNumberInMethodIsFlagged() {
        List<Issue> issues = run("class T { int m(){ return 42 * 7; } }");
        assertEquals(2, issues.size());
        assertEquals(IssueType.MAGIC_NUMBER, issues.get(0).getType());
    }

    @Test
    void smallNumbersAreNotFlagged() {
        assertTrue(run("class T { int m(){ return 0 + 1 + 2; } }").isEmpty());
    }

    @Test
    void constantFieldIsNotFlagged() {
        assertTrue(run("class T { static final int MAX = 9999; }").isEmpty());
    }
}
