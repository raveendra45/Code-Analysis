package com.inspector.service.analysis.rules.security;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.ObjectCreationExpr;
import com.inspector.domain.enums.IssueCategory;
import com.inspector.domain.enums.IssueSeverity;
import com.inspector.domain.model.Issue;
import com.inspector.domain.model.Scan;
import com.inspector.service.analysis.rules.Rule;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class InsecureDeserRule implements Rule {

    @Override
    public String getId() { return "SB-SEC-007"; }

    @Override
    public String getName() { return "Potentially Insecure Deserialization"; }

    @Override
    public IssueCategory getCategory() { return IssueCategory.SECURITY; }

    @Override
    public IssueSeverity getSeverity() { return IssueSeverity.CRITICAL; }

    @Override
    public String getRecommendation() {
        return "Avoid using raw ObjectInputStream.readObject() on untrusted data. Use a more secure format like JSON (Jackson) with strict typing, or implement look-ahead deserialization validation.";
    }

    @Override
    public List<Issue> analyze(CompilationUnit cu, String filePath, Scan scan) {
        List<Issue> issues = new ArrayList<>();

        List<ObjectCreationExpr> creations = cu.findAll(ObjectCreationExpr.class, oc -> 
            oc.getType().getNameAsString().equals("ObjectInputStream"));

        for (ObjectCreationExpr creation : creations) {
            issues.add(buildIssue(
                    scan, 
                    filePath, 
                    creation.getBegin().isPresent() ? creation.getBegin().get().line : 0, 
                    creation.getBegin().isPresent() ? creation.getBegin().get().column : 0, 
                    creation.toString(), 
                    "Usage of ObjectInputStream detected. Untrusted data deserialized here could lead to Remote Code Execution (RCE) vulnerabilities."
            ));
        }

        return issues;
    }
}
