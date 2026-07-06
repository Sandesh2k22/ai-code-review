package com.codereview.engine.rules;

import com.codereview.engine.TestSupport;
import com.codereview.engine.model.Issue;
import com.codereview.engine.model.IssueType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Guards the historical bug where {@code findAll} included the loop node itself,
 * causing every single loop to be reported as nested.
 */
class NestedLoopRuleTest {

    private final NestedLoopRule rule = new NestedLoopRule();

    private List<Issue> run(String src) {
        return rule.apply(TestSupport.parse(src), "T.java");
    }

    @Test
    void singleLoopIsNotFlagged() {
        assertTrue(run("class T { void m(){ for(int i=0;i<3;i++){ System.out.println(i); } } }").isEmpty());
    }

    @Test
    void siblingLoopsAreNotFlagged() {
        String src = "class T { void m(){"
                + " for(int i=0;i<3;i++){ System.out.println(i); }"
                + " while(false){ break; } } }";
        assertTrue(run(src).isEmpty());
    }

    @Test
    void forInsideForIsFlaggedOnce() {
        String src = "class T { void m(){ for(int i=0;i<3;i++){ for(int j=0;j<3;j++){ int x=i+j; } } } }";
        List<Issue> issues = run(src);
        assertEquals(1, issues.size());
        assertEquals(IssueType.NESTED_LOOP, issues.get(0).getType());
        assertEquals("m", issues.get(0).getMethodName());
    }

    @Test
    void forEachInsideWhileIsFlagged() {
        String src = "import java.util.List; class T { void m(List<Integer> xs){ while(true){ for(Integer x: xs){ System.out.println(x); } break; } } }";
        assertEquals(1, run(src).size());
    }

    @Test
    void doWhileInsideForIsFlagged() {
        String src = "class T { void m(){ for(int i=0;i<3;i++){ int j=0; do { j++; } while(j<3); } } }";
        assertEquals(1, run(src).size());
    }
}
