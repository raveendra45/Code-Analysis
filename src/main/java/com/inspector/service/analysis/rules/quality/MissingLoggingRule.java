package com.inspector.service.analysis.rules.quality;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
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
public class MissingLoggingRule implements Rule {

    @Override
    public String getId() { return "SB-QUA-008"; }

    @Override
    public String getName() { return "Service Method Missing Logging"; }

    @Override
    public IssueCategory getCategory() { return IssueCategory.QUALITY; }

    @Override
    public IssueSeverity getSeverity() { return IssueSeverity.LOW; }

    @Override
    public String getRecommendation() {
        return "Add logging statements (log.info, log.error, etc.) to your service methods, especially for business logic entry points. Proper logging is essential for production debugging.";
    }

    @Override
    public List<Issue> analyze(CompilationUnit cu, String filePath, Scan scan) {
        List<Issue> issues = new ArrayList<>();

        List<ClassOrInterfaceDeclaration> services = cu.findAll(ClassOrInterfaceDeclaration.class, c -> 
            c.getAnnotations().stream().anyMatch(a -> a.getNameAsString().equals("Service")));

        for (ClassOrInterfaceDeclaration service : services) {
            for (MethodDeclaration method : service.getMethods()) {
                if (method.isPublic() && method.getBody().isPresent()) {
                    boolean hasLogging = method.findAll(MethodCallExpr.class).stream()
                            .anyMatch(mc -> {
                                String scope = mc.getScope().map(Object::toString).orElse("").toLowerCase();
                                return scope.equals("log") || scope.equals("logger");
                            });
                    
                    if (!hasLogging && method.getBody().get().getStatements().size() > 2) {
                        issues.add(buildIssue(
                                scan, 
                                filePath, 
                                method.getBegin().isPresent() ? method.getBegin().get().line : 0, 
                                method.getBegin().isPresent() ? method.getBegin().get().column : 0, 
                                method.getNameAsString(), 
                                "Service method with significant logic but no logging detected. This may complicate production troubleshooting."
                        ));
                    }
                }
            }
        }

        return issues;
    }
}
