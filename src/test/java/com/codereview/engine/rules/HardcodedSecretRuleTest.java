package com.codereview.engine.rules;

import com.codereview.engine.TestSupport;
import com.codereview.engine.model.Issue;
import com.codereview.engine.model.IssueType;
import com.codereview.engine.model.Severity;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HardcodedSecretRuleTest {

    private final HardcodedSecretRule rule = new HardcodedSecretRule();

    private List<Issue> run(String src) {
        return rule.apply(TestSupport.parse(src), "T.java");
    }

    @Test
    void hardcodedPasswordDeclarationIsFlagged() {
        List<Issue> issues = run("class T { void m(){ String password = \"hunter2\"; } }");
        assertEquals(1, issues.size());
        assertEquals(IssueType.HARDCODED_SECRET, issues.get(0).getType());
        assertEquals(Severity.HIGH, issues.get(0).getSeverity());
    }

    @Test
    void apiKeyFieldAssignmentIsFlagged() {
        String src = "class T { String apiKey; void init(){ this.apiKey = \"abc123\"; } }";
        assertEquals(1, run(src).size());
    }

    @Test
    void nonSecretNameIsNotFlagged() {
        assertTrue(run("class T { void m(){ String username = \"bob\"; } }").isEmpty());
    }

    @Test
    void emptySecretValueIsNotFlagged() {
        assertTrue(run("class T { void m(){ String password = \"\"; } }").isEmpty());
    }
}
