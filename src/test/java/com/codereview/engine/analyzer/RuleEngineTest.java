package com.codereview.engine.analyzer;

import com.codereview.engine.TestSupport;
import com.codereview.engine.model.Issue;
import com.codereview.engine.model.IssueType;
import com.codereview.engine.util.RuleConfig;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RuleEngineTest {

    @Test
    void aggregatesFindingsFromMultipleRules() {
        // God class (3 methods, max 2) + nested loop + hardcoded secret.
        String src = "class T {"
                + " void a(){ String password = \"p@ss\"; }"
                + " void b(){ for(int i=0;i<3;i++){ for(int j=0;j<3;j++){ int x=i+j; } } }"
                + " void c(){} }";

        RuleEngine engine = new RuleEngine(new RuleConfig(40, 2, 2));
        List<Issue> issues = engine.execute(TestSupport.parse(src), "T.java");

        Set<IssueType> types = issues.stream().map(Issue::getType).collect(Collectors.toSet());
        assertTrue(types.contains(IssueType.GOD_CLASS));
        assertTrue(types.contains(IssueType.NESTED_LOOP));
        assertTrue(types.contains(IssueType.HARDCODED_SECRET));
    }

    @Test
    void cleanCodeProducesNoIssues() {
        String src = "class Clean { int add(int a, int b){ return a + b; } }";
        List<Issue> issues = new RuleEngine(RuleConfig.defaults())
                .execute(TestSupport.parse(src), "Clean.java");
        assertEquals(0, issues.size());
    }
}
