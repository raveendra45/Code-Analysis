package com.inspector.service.analysis.rules.quality;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.inspector.domain.enums.IssueCategory;
import com.inspector.domain.enums.IssueSeverity;
import com.inspector.domain.model.Issue;
import com.inspector.domain.model.Scan;
import com.inspector.service.analysis.rules.Rule;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class StandardErrorResponseRule implements Rule {

    @Override
    public String getId() { return "SB-QUA-009"; }

    @Override
    public String getName() { return "Non-Standard Exception Handler Return Type"; }

    @Override
    public IssueCategory getCategory() { return IssueCategory.QUALITY; }

    @Override
    public IssueSeverity getSeverity() { return IssueSeverity.MEDIUM; }

    @Override
    public String getRecommendation() {
        return "Return org.springframework.http.ProblemDetail or ResponseEntity instead of raw Strings/Maps from @ExceptionHandler methods. This complies with standard RFC-7807 problem details.";
    }

    @Override
    public List<Issue> analyze(CompilationUnit cu, String filePath, Scan scan) {
        List<Issue> issues = new ArrayList<>();

        List<MethodDeclaration> handlers = cu.findAll(MethodDeclaration.class, m -> 
            m.getAnnotations().stream().anyMatch(a -> a.getNameAsString().equals("ExceptionHandler")));

        for (MethodDeclaration handler : handlers) {
            String returnType = handler.getType().asString();
            if (!returnType.contains("ResponseEntity") && !returnType.contains("ProblemDetail")) {
                issues.add(buildIssue(
                        scan, 
                        filePath, 
                        handler.getBegin().isPresent() ? handler.getBegin().get().line : 0, 
                        handler.getBegin().isPresent() ? handler.getBegin().get().column : 0, 
                        handler.getNameAsString(), 
                        "Exception handler returns non-standard type: " + returnType + ". Use RFC-7807 ProblemDetail for better API consistency."
                ));
            }
        }

        return issues;
    }
}
