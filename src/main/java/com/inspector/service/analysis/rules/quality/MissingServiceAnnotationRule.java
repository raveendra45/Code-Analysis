package com.inspector.service.analysis.rules.quality;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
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
public class MissingServiceAnnotationRule implements Rule {

    @Override
    public String getId() { return "SB-QUA-006"; }

    @Override
    public String getName() { return "Missing @Service Annotation in Service Package"; }

    @Override
    public IssueCategory getCategory() { return IssueCategory.QUALITY; }

    @Override
    public IssueSeverity getSeverity() { return IssueSeverity.MEDIUM; }

    @Override
    public String getRecommendation() {
        return "Add the @org.springframework.stereotype.Service annotation to this class to ensure it is picked up by Spring's component scanning and handled correctly.";
    }

    @Override
    public List<Issue> analyze(CompilationUnit cu, String filePath, Scan scan) {
        List<Issue> issues = new ArrayList<>();

        // If file contains "service" in path and defines a class ending in "Service"
        if (filePath.toLowerCase().contains("service")) {
            List<ClassOrInterfaceDeclaration> classes = cu.findAll(ClassOrInterfaceDeclaration.class, c -> 
                    !c.isInterface() && c.getNameAsString().toLowerCase().endsWith("service"));

            for (ClassOrInterfaceDeclaration clazz : classes) {
                boolean hasServiceAnnotation = clazz.getAnnotations().stream()
                        .anyMatch(a -> a.getNameAsString().equals("Service"));
                
                if (!hasServiceAnnotation) {
                    issues.add(buildIssue(
                            scan, 
                            filePath, 
                            clazz.getBegin().isPresent() ? clazz.getBegin().get().line : 0, 
                            clazz.getBegin().isPresent() ? clazz.getBegin().get().column : 0, 
                            clazz.getNameAsString(), 
                            "Class looks like a service based on its name/path but is missing the @Service annotation. It won't be managed by Spring's IoC container."
                    ));
                }
            }
        }

        return issues;
    }
}
