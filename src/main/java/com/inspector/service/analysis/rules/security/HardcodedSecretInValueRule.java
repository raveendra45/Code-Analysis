package com.inspector.service.analysis.rules.security;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.AnnotationExpr;
import com.github.javaparser.ast.expr.MemberValuePair;
import com.inspector.domain.enums.IssueCategory;
import com.inspector.domain.enums.IssueSeverity;
import com.inspector.domain.model.Issue;
import com.inspector.domain.model.Scan;
import com.inspector.service.analysis.rules.Rule;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class HardcodedSecretInValueRule implements Rule {

    @Override
    public String getId() { return "SB-SEC-004"; }

    @Override
    public String getName() { return "Hardcoded Secret or Plaintext Default in @Value"; }

    @Override
    public IssueCategory getCategory() { return IssueCategory.SECURITY; }

    @Override
    public IssueSeverity getSeverity() { return IssueSeverity.HIGH; }

    @Override
    public String getRecommendation() {
        return "Remove the plaintext secret from the @Value default. Use ${ENV_VAR:default} safely or inject via a production-grade external configuration.";
    }

    @Override
    public List<Issue> analyze(CompilationUnit cu, String filePath, Scan scan) {
        List<Issue> issues = new ArrayList<>();

        List<AnnotationExpr> valueAnnotations = cu.findAll(AnnotationExpr.class, a -> a.getNameAsString().equals("Value"));

        for (AnnotationExpr annotation : valueAnnotations) {
            String content = annotation.toString();
            // Check for @Value("secret_here") or @Value("${prop:secret_here}")
            // Highly heuristic: if it looks like a property but has a default that isn't just an empty string or simple placeholder
            if (content.contains(":") && !content.contains("${") && !content.contains("}")) {
                // Not a property, just a literal string with a colon? Likely just a string.
            } else if (content.contains(":")) {
                 String defaultValue = content.substring(content.indexOf(":") + 1, content.length() - 2);
                 if (defaultValue.length() > 5 && !defaultValue.startsWith("${")) {
                     issues.add(buildIssue(
                            scan, 
                            filePath, 
                            annotation.getBegin().isPresent() ? annotation.getBegin().get().line : 0, 
                            annotation.getBegin().isPresent() ? annotation.getBegin().get().column : 0, 
                            content, 
                            "Annotation @Value contains a default value which appears to be a hardcoded secret."
                     ));
                 }
            }
        }

        return issues;
    }
}
