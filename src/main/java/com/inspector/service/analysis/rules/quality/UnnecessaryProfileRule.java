package com.inspector.service.analysis.rules.quality;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.inspector.domain.enums.IssueCategory;
import com.inspector.domain.enums.IssueSeverity;
import com.inspector.domain.model.Issue;
import com.inspector.domain.model.Scan;
import com.inspector.service.analysis.rules.Rule;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class UnnecessaryProfileRule implements Rule {

    @Override
    public String getId() { return "SB-QUA-010"; }

    @Override
    public String getName() { return "Hardcoded Profile Configuration"; }

    @Override
    public IssueCategory getCategory() { return IssueCategory.QUALITY; }

    @Override
    public IssueSeverity getSeverity() { return IssueSeverity.LOW; }

    @Override
    public String getRecommendation() {
        return "Prefer externalizing environmental differences via configuration properties (e.g., using @ConditionalOnProperty) rather than hardcoding @Profile(\"dev\") at the class level. This makes classes more reusable across different testing/production environments.";
    }

    @Override
    public List<Issue> analyze(CompilationUnit cu, String filePath, Scan scan) {
        List<Issue> issues = new ArrayList<>();

        List<ClassOrInterfaceDeclaration> classes = cu.findAll(ClassOrInterfaceDeclaration.class, c -> 
            c.getAnnotations().stream().anyMatch(a -> a.getNameAsString().equals("Profile")));

        for (ClassOrInterfaceDeclaration clazz : classes) {
            issues.add(buildIssue(
                    scan, 
                    filePath, 
                    clazz.getBegin().isPresent() ? clazz.getBegin().get().line : 0, 
                    clazz.getBegin().isPresent() ? clazz.getBegin().get().column : 0, 
                    clazz.getNameAsString(), 
                    "Class explicitly constrained to Spring Profile(s) via @Profile annotation. This can hinder environmental flexibility."
            ));
        }

        return issues;
    }
}
