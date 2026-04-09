package com.inspector.service.analysis.rules.quality;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.inspector.domain.enums.IssueCategory;
import com.inspector.domain.enums.IssueSeverity;
import com.inspector.domain.model.Issue;
import com.inspector.domain.model.Scan;
import com.inspector.service.analysis.rules.Rule;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class MissingValidAnnotationRule implements Rule {

    @Override
    public String getId() { return "SB-QUA-002"; }

    @Override
    public String getName() { return "Missing @Valid on @RequestBody Parameter"; }

    @Override
    public IssueCategory getCategory() { return IssueCategory.QUALITY; }

    @Override
    public IssueSeverity getSeverity() { return IssueSeverity.MEDIUM; }

    @Override
    public String getRecommendation() {
        return "Add @jakarta.validation.Valid or @org.springframework.validation.annotation.Validated to the @RequestBody parameter to ensure incoming data is validated.";
    }

    @Override
    public List<Issue> analyze(CompilationUnit cu, String filePath, Scan scan) {
        List<Issue> issues = new ArrayList<>();

        List<MethodDeclaration> controllers = cu.findAll(MethodDeclaration.class, m -> 
            m.getAnnotations().stream().anyMatch(a -> {
                String name = a.getNameAsString();
                return name.equals("PostMapping") || name.equals("PutMapping") || name.equals("PatchMapping");
            })
        );

        for (MethodDeclaration method : controllers) {
            for (Parameter parameter : method.getParameters()) {
                boolean isRequestBody = parameter.getAnnotations().stream()
                        .anyMatch(a -> a.getNameAsString().equals("RequestBody"));
                
                if (isRequestBody) {
                    boolean hasValid = parameter.getAnnotations().stream()
                            .anyMatch(a -> a.getNameAsString().equals("Valid") || a.getNameAsString().equals("Validated"));
                    
                    if (!hasValid) {
                        issues.add(buildIssue(
                                scan, 
                                filePath, 
                                parameter.getBegin().isPresent() ? parameter.getBegin().get().line : 0, 
                                parameter.getBegin().isPresent() ? parameter.getBegin().get().column : 0, 
                                parameter.toString(), 
                                "Controller endpoint receives @RequestBody without validation. Passwords, emails, or size constraints might be unchecked."
                        ));
                    }
                }
            }
        }

        return issues;
    }
}
