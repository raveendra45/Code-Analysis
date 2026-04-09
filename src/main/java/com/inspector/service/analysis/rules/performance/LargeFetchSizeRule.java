package com.inspector.service.analysis.rules.performance;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.inspector.domain.enums.IssueCategory;
import com.inspector.domain.enums.IssueSeverity;
import com.inspector.domain.model.Issue;
import com.inspector.domain.model.Scan;
import com.inspector.service.analysis.rules.Rule;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class LargeFetchSizeRule implements Rule {

    @Override
    public String getId() { return "SB-PER-003"; }

    @Override
    public String getName() { return "Repository findAll() without Pagination"; }

    @Override
    public IssueCategory getCategory() { return IssueCategory.PERFORMANCE; }

    @Override
    public IssueSeverity getSeverity() { return IssueSeverity.MEDIUM; }

    @Override
    public String getRecommendation() {
        return "Use Pageable or Slice parameters in repository methods instead of fetching the entire table. For example: repository.findAll(PageRequest.of(0, 10))";
    }

    @Override
    public List<Issue> analyze(CompilationUnit cu, String filePath, Scan scan) {
        List<Issue> issues = new ArrayList<>();

        List<MethodCallExpr> findAllCalls = cu.findAll(MethodCallExpr.class, m -> 
            m.getNameAsString().equals("findAll") && m.getArguments().isEmpty()
        );

        for (MethodCallExpr call : findAllCalls) {
            String scope = call.getScope().map(Object::toString).orElse("").toLowerCase();
            if (scope.contains("repo") || scope.contains("repository")) {
                issues.add(buildIssue(
                        scan, 
                        filePath, 
                        call.getBegin().isPresent() ? call.getBegin().get().line : 0, 
                        call.getBegin().isPresent() ? call.getBegin().get().column : 0, 
                        call.toString(), 
                        "Unbounded fetch from repository. Calling findAll() without pagination parameters can lead to OutOfMemoryError as the table grows."
                ));
            }
        }

        return issues;
    }
}
