package com.inspector.service.analysis.rules.quality;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.inspector.domain.enums.IssueCategory;
import com.inspector.domain.enums.IssueSeverity;
import com.inspector.domain.model.Issue;
import com.inspector.domain.model.Scan;
import com.inspector.service.analysis.rules.Rule;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class AutowiredFieldInjectionRule implements Rule {

    @Override
    public String getId() { return "SB-QUA-003"; }

    @Override
    public String getName() { return "Use Constructor Injection instead of @Autowired Field Injection"; }

    @Override
    public IssueCategory getCategory() { return IssueCategory.QUALITY; }

    @Override
    public IssueSeverity getSeverity() { return IssueSeverity.LOW; }

    @Override
    public String getRecommendation() {
        return "Remove @Autowired from the field and use constructor-based dependency injection. Constructor injection is preferred for better testability and immutability.";
    }

    @Override
    public List<Issue> analyze(CompilationUnit cu, String filePath, Scan scan) {
        List<Issue> issues = new ArrayList<>();

        List<FieldDeclaration> fields = cu.findAll(FieldDeclaration.class, f -> f.getAnnotations().stream()
                .anyMatch(a -> a.getNameAsString().equals("Autowired")));

        for (FieldDeclaration field : fields) {
            issues.add(buildIssue(
                    scan, 
                    filePath, 
                    field.getBegin().isPresent() ? field.getBegin().get().line : 0, 
                    field.getBegin().isPresent() ? field.getBegin().get().column : 0, 
                    field.toString(), 
                    "Field injection detected. While supported, Spring Boot best practices recommend constructor injection for clearer dependency management."
            ));
        }

        return issues;
    }
}
