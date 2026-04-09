package com.inspector.service.analysis.rules.quality;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.stmt.CatchClause;
import com.inspector.domain.enums.IssueCategory;
import com.inspector.domain.enums.IssueSeverity;
import com.inspector.domain.model.Issue;
import com.inspector.domain.model.Scan;
import com.inspector.service.analysis.rules.Rule;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class EmptyCatchBlockRule implements Rule {

    @Override
    public String getId() { return "SB-QUA-007"; }

    @Override
    public String getName() { return "Empty or Silent Catch Block"; }

    @Override
    public IssueCategory getCategory() { return IssueCategory.QUALITY; }

    @Override
    public IssueSeverity getSeverity() { return IssueSeverity.MEDIUM; }

    @Override
    public String getRecommendation() {
        return "At a minimum, log the exception or rethrow it. Silencing exceptions makes debugging difficult and can hide serious runtime issues.";
    }

    @Override
    public List<Issue> analyze(CompilationUnit cu, String filePath, Scan scan) {
        List<Issue> issues = new ArrayList<>();

        List<CatchClause> catches = cu.findAll(CatchClause.class, c -> 
            c.getBody().getStatements().isEmpty()
        );

        for (CatchClause catchClause : catches) {
            issues.add(buildIssue(
                    scan, 
                    filePath, 
                    catchClause.getBegin().isPresent() ? catchClause.getBegin().get().line : 0, 
                    catchClause.getBegin().isPresent() ? catchClause.getBegin().get().column : 0, 
                    catchClause.toString(), 
                    "Empty catch block detected. This is a bad practice as it silentely ignores potential errors."
            ));
        }

        return issues;
    }
}
