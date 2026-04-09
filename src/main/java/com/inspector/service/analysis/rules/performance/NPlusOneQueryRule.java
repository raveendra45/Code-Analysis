package com.inspector.service.analysis.rules.performance;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.FieldDeclaration;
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
public class NPlusOneQueryRule implements Rule {

    @Override
    public String getId() { return "SB-PER-001"; }

    @Override
    public String getName() { return "Potential N+1 Query Risk (EAGER Fetch)"; }

    @Override
    public IssueCategory getCategory() { return IssueCategory.PERFORMANCE; }

    @Override
    public IssueSeverity getSeverity() { return IssueSeverity.HIGH; }

    @Override
    public String getRecommendation() {
        return "Change fetch = FetchType.EAGER to fetch = FetchType.LAZY. Use JOIN FETCH in JPQL or EntityGraphs when eager loading is absolutely required.";
    }

    @Override
    public List<Issue> analyze(CompilationUnit cu, String filePath, Scan scan) {
        List<Issue> issues = new ArrayList<>();

        // Locate @OneToMany, @ManyToOne, @ManyToMany, @OneToOne
        List<FieldDeclaration> fields = cu.findAll(FieldDeclaration.class, f -> f.getAnnotations().stream()
            .anyMatch(a -> {
                String name = a.getNameAsString();
                return name.equals("OneToMany") || name.equals("ManyToOne") || 
                       name.equals("ManyToMany") || name.equals("OneToOne");
            })
        );

        for (FieldDeclaration field : fields) {
            for (AnnotationExpr annotation : field.getAnnotations()) {
                String name = annotation.getNameAsString();
                
                // ManyToOne and OneToOne default to EAGER.
                // OneToMany and ManyToMany default to LAZY.
                
                boolean isEagerExplicitly = annotation.toString().contains("EAGER");
                boolean defaultsToEager = (name.equals("ManyToOne") || name.equals("OneToOne"));
                boolean isLazyExplicitly = annotation.toString().contains("LAZY");

                if (isEagerExplicitly || (defaultsToEager && !isLazyExplicitly)) {
                    issues.add(buildIssue(
                        scan, 
                        filePath, 
                        field.getBegin().isPresent() ? field.getBegin().get().line : 0, 
                        field.getBegin().isPresent() ? field.getBegin().get().column : 0, 
                        field.toString(), 
                        "Field uses EAGER fetching natively or by default, risking massive N+1 query performance degradation on large datasets."
                    ));
                }
            }
        }

        return issues;
    }
}
