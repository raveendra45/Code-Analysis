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
public class PublicMethodInServiceRule implements Rule {

    @Override
    public String getId() { return "SB-QUA-004"; }

    @Override
    public String getName() { return "Service Methods Should be Public for Proxying"; }

    @Override
    public IssueCategory getCategory() { return IssueCategory.QUALITY; }

    @Override
    public IssueSeverity getSeverity() { return IssueSeverity.MEDIUM; }

    @Override
    public String getRecommendation() {
        return "Ensure that methods inside @Service annotated classes, especially those requiring @Transactional or security checks, are public to allow Spring to properly proxy them.";
    }

    @Override
    public List<Issue> analyze(CompilationUnit cu, String filePath, Scan scan) {
        List<Issue> issues = new ArrayList<>();

        // Find classes with @Service
        List<ClassOrInterfaceDeclaration> services = cu.findAll(ClassOrInterfaceDeclaration.class, c -> 
            c.getAnnotations().stream().anyMatch(a -> a.getNameAsString().equals("Service")));

        for (ClassOrInterfaceDeclaration service : services) {
            service.getMethods().forEach(m -> {
                if (!m.isPublic() && (m.getAnnotations().toString().contains("Transactional") || m.getAnnotations().toString().contains("Secure"))) {
                    issues.add(buildIssue(
                        scan, 
                        filePath, 
                        m.getBegin().isPresent() ? m.getBegin().get().line : 0, 
                        m.getBegin().isPresent() ? m.getBegin().get().column : 0, 
                        m.getDeclarationAsString(), 
                        "Private or protected method in @Service with @Transactional won't be proxied correctly by Spring. Make it public."
                    ));
                }
            });
        }

        return issues;
    }
}
