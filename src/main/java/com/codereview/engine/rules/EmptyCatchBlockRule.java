package com.codereview.engine.rules;

import com.codereview.engine.model.Issue;
import com.codereview.engine.model.IssueType;
import com.codereview.engine.model.Severity;
import com.codereview.engine.util.AstUtils;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.stmt.CatchClause;

import java.util.ArrayList;
import java.util.List;

public class EmptyCatchBlockRule implements CodeRule {

    @Override
    public List<Issue> apply(CompilationUnit cu, String fileName) {
        List<Issue> issues = new ArrayList<>();

        cu.findAll(CatchClause.class).forEach(catchClause -> {
            boolean noStatements = catchClause.getBody().getStatements().isEmpty();
            boolean noComment = catchClause.getBody().getAllContainedComments().isEmpty()
                    && catchClause.getBody().getComment().isEmpty();

            if (noStatements && noComment) {
                issues.add(new Issue(
                        fileName,
                        AstUtils.enclosingClassName(catchClause),
                        AstUtils.enclosingMethodName(catchClause),
                        IssueType.EMPTY_CATCH,
                        Severity.MEDIUM,
                        AstUtils.beginLine(catchClause)
                ));
            }
        });

        return issues;
    }
}
