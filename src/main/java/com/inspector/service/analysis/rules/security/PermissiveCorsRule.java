package com.inspector.service.analysis.rules.security;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.AnnotationExpr;
import com.github.javaparser.ast.expr.MemberValuePair;
import com.inspector.domain.enums.IssueCategory;
import com.inspector.domain.enums.IssueSeverity;
import com.inspector.domain.model.Issue;
import com.inspector.domain.model.Scan;
import com.inspector.service.analysis.rules.Rule;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class PermissiveCorsRule implements Rule {

    @Override
    public String getId() { return "SB-SEC-002"; }

    @Override
    public String getName() { return "Insecure CORS Policy Detected (Wildcard *)"; }

    @Override
    public IssueCategory getCategory() { return IssueCategory.SECURITY; }

    @Override
    public IssueSeverity getSeverity() { return IssueSeverity.HIGH; }

    @Override
    public String getRecommendation() {
        return "Explicitly define allowed origins instead of using a wildcard (*). For example: origins = {\"https://app.example.com\"}";
    }

    @Override
    public List<Issue> analyze(CompilationUnit cu, String filePath, Scan scan) {
        List<Issue> issues = new ArrayList<>();

        // Check @CrossOrigin on classes and methods
        List<AnnotationExpr> annotations = cu.findAll(AnnotationExpr.class, a -> a.getNameAsString().equals("CrossOrigin"));

        for (AnnotationExpr annotation : annotations) {
            String fullAnnotation = annotation.toString();
            
            // Heuristic check for "*" in origins
            if (fullAnnotation.contains("\"*\"") || fullAnnotation.contains("'*'")) {
                issues.add(buildIssue(
                        scan, 
                        filePath, 
                        annotation.getBegin().isPresent() ? annotation.getBegin().get().line : 0, 
                        annotation.getBegin().isPresent() ? annotation.getBegin().get().column : 0, 
                        fullAnnotation, 
                        "Permissive CORS policy detected. Allowing all origins (*) exposes the API to Cross-Site Request Forgery (CSRF) and unwanted access."
                ));
            }
        }

        return issues;
    }
}
