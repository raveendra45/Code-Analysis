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
import java.util.Collections;
import java.util.List;

@Component
public class MissingRestControllerAdviceRule implements Rule {

    @Override
    public String getId() { return "SB-QUA-005"; }

    @Override
    public String getName() { return "Missing Global Exception Handler (@RestControllerAdvice)"; }

    @Override
    public IssueCategory getCategory() { return IssueCategory.QUALITY; }

    @Override
    public IssueSeverity getSeverity() { return IssueSeverity.LOW; }

    @Override
    public String getRecommendation() {
        return "Create a global exception handler class annotated with @RestControllerAdvice to consistently handle errors across all controllers.";
    }

    @Override
    public List<Issue> analyze(CompilationUnit cu, String filePath, Scan scan) {
        // This is a project-level rule, but our rule engine runs per-file.
        // We'll report an issue if we find a Controller but no Advice in the SAME file (unlikely)
        // OR better: the AnalysisOrchestrator can handle project-wide rules.
        // For now, if we see a file with @RestController but no @RestControllerAdvice in the project 
        // (This rule is heuristic-based on file content)
        
        boolean hasRestController = cu.findAll(ClassOrInterfaceDeclaration.class, c -> 
            c.getAnnotations().stream().anyMatch(a -> a.getNameAsString().equals("RestController"))
        ).size() > 0;

        if (hasRestController) {
            // Check if THIS file has an Advice (some devs put them in controllers)
            boolean hasAdvice = cu.findAll(ClassOrInterfaceDeclaration.class, c -> 
                c.getAnnotations().stream().anyMatch(a -> a.getNameAsString().equals("RestControllerAdvice"))
            ).size() > 0;
            
            if (!hasAdvice) {
                // We'll report it as an "info" level reminder for every controller found.
                // In a more complex engine, we'd only report this once per scan.
                return List.of(buildIssue(
                        scan, 
                        filePath, 
                        1, 
                        1, 
                        "Controller File: " + filePath, 
                        "Verification suggested: Ensure a @RestControllerAdvice exists for uniform Exception handling."
                ));
            }
        }

        return Collections.emptyList();
    }
}
