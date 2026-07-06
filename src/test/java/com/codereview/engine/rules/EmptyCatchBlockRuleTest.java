package com.codereview.engine.rules;

import com.codereview.engine.TestSupport;
import com.codereview.engine.model.Issue;
import com.codereview.engine.model.IssueType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmptyCatchBlockRuleTest {

    private final EmptyCatchBlockRule rule = new EmptyCatchBlockRule();

    private List<Issue> run(String src) {
        return rule.apply(TestSupport.parse(src), "T.java");
    }

    @Test
    void emptyCatchIsFlagged() {
        String src = "class T { void m(){ try { throw new RuntimeException(); } catch(Exception e){} } }";
        List<Issue> issues = run(src);
        assertEquals(1, issues.size());
        assertEquals(IssueType.EMPTY_CATCH, issues.get(0).getType());
    }

    @Test
    void catchWithStatementIsNotFlagged() {
        String src = "class T { void m(){ try { int x=1; } catch(Exception e){ System.out.println(e); } } }";
        assertTrue(run(src).isEmpty());
    }

    @Test
    void catchWithExplanatoryCommentIsNotFlagged() {
        String src = "class T { void m(){ try { int x=1; } catch(Exception e){ /* intentionally ignored */ } } }";
        assertTrue(run(src).isEmpty());
    }
}
