package com.inspector.service.analysis.rules.security;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.AnnotationExpr;
import com.inspector.domain.enums.IssueCategory;
import com.inspector.domain.enums.IssueSeverity;
import com.inspector.domain.model.Issue;
import com.inspector.domain.model.Scan;
import com.inspector.service.analysis.rules.Rule;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class OverlyPermissiveControllerRule implements Rule {

    @Override
    public String getId() { return "SB-SEC-005"; }

    @Override
    public String getName() { return "Ambiguous or Overly Permissive Request Mapping"; }

    @Override
    public IssueCategory getCategory() { return IssueCategory.SECURITY; }

    @Override
    public IssueSeverity getSeverity() { return IssueSeverity.MEDIUM; }

    @Override
    public String getRecommendation() {
        return "Use specific mapping annotations (@GetMapping, @PostMapping, etc.) instead of @RequestMapping without a method attribute. This reduces the attack surface and prevents unwanted HTTP methods from reaching your logic.";
    }

    @Override
    public List<Issue> analyze(CompilationUnit cu, String filePath, Scan scan) {
        List<Issue> issues = new ArrayList<>();

        List<MethodDeclaration> methods = cu.findAll(MethodDeclaration.class);

        for (MethodDeclaration method : methods) {
            for (AnnotationExpr annotation : method.getAnnotations()) {
                if (annotation.getNameAsString().equals("RequestMapping")) {
                    String annotationStr = annotation.toString();
                    if (!annotationStr.contains("method") && !annotationStr.contains("RequestMethod.")) {
                        issues.add(buildIssue(
                                scan, 
                                filePath, 
                                annotation.getBegin().isPresent() ? annotation.getBegin().get().line : 0, 
                                annotation.getBegin().isPresent() ? annotation.getBegin().get().column : 0, 
                                annotation.toString(), 
                                "Detected @RequestMapping without a specific HTTP method restriction. This method is now accessible via all HTTP verbs."
                        ));
                    }
                }
            }
        }

        return issues;
    }
}
