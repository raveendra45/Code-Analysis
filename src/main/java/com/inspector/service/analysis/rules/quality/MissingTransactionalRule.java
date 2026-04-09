package com.inspector.service.analysis.rules.quality;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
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
public class MissingTransactionalRule implements Rule {

    @Override
    public String getId() { return "SB-QUA-001"; }

    @Override
    public String getName() { return "Missing @Transactional on Modifying Service Method"; }

    @Override
    public IssueCategory getCategory() { return IssueCategory.QUALITY; }

    @Override
    public IssueSeverity getSeverity() { return IssueSeverity.HIGH; }

    @Override
    public String getRecommendation() {
        return "Add @org.springframework.transaction.annotation.Transactional to the method or class to ensure atomic database operations.";
    }

    @Override
    public List<Issue> analyze(CompilationUnit cu, String filePath, Scan scan) {
        List<Issue> issues = new ArrayList<>();

        // Locate classes annotated with @Service
        List<ClassOrInterfaceDeclaration> services = cu.findAll(ClassOrInterfaceDeclaration.class, 
            c -> c.getAnnotations().stream().anyMatch(a -> a.getNameAsString().equals("Service")));

        for (ClassOrInterfaceDeclaration service : services) {
            
            // If the whole class is @Transactional, we skip
            boolean isClassTransactional = service.getAnnotations().stream()
                .anyMatch(a -> a.getNameAsString().equals("Transactional"));
                
            if (isClassTransactional) continue;

            // Locate methods that sound like state modifiers: save, update, delete, create
            List<MethodDeclaration> methods = service.findAll(MethodDeclaration.class);
            for (MethodDeclaration method : methods) {
                String methodName = method.getNameAsString().toLowerCase();
                if (methodName.startsWith("save") || methodName.startsWith("update") || 
                    methodName.startsWith("delete") || methodName.startsWith("create")) {
                    
                    boolean hasTransactional = method.getAnnotations().stream()
                        .anyMatch(a -> a.getNameAsString().equals("Transactional"));

                    if (!hasTransactional) {
                        issues.add(buildIssue(
                            scan, 
                            filePath, 
                            method.getBegin().isPresent() ? method.getBegin().get().line : 0, 
                            method.getBegin().isPresent() ? method.getBegin().get().column : 0, 
                            method.getDeclarationAsString(), 
                            "Service method modifies state but lacks @Transactional annotation."
                        ));
                    }
                }
            }
        }

        return issues;
    }
}
