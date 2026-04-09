package com.inspector.service.analysis.rules.security;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.StringLiteralExpr;
import com.inspector.domain.enums.IssueCategory;
import com.inspector.domain.enums.IssueSeverity;
import com.inspector.domain.model.Issue;
import com.inspector.domain.model.Scan;
import com.inspector.service.analysis.rules.Rule;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class HardcodedSecretRule implements Rule {

    private static final String[] SECRET_KEYWORDS = {"password", "secret", "token", "apikey", "api_key", "credentials"};

    @Override
    public String getId() { return "SB-SEC-001"; }

    @Override
    public String getName() { return "Hardcoded Secret / Password Detected"; }

    @Override
    public IssueCategory getCategory() { return IssueCategory.SECURITY; }

    @Override
    public IssueSeverity getSeverity() { return IssueSeverity.CRITICAL; }

    @Override
    public String getRecommendation() {
        return "Move this secret to application.yml and inject it via @Value(\"${my.secret}\") or Environment variables. Never commit secrets to source code.";
    }

    @Override
    public List<Issue> analyze(CompilationUnit cu, String filePath, Scan scan) {
        List<Issue> issues = new ArrayList<>();

        List<VariableDeclarator> variables = cu.findAll(VariableDeclarator.class);

        for (VariableDeclarator var : variables) {
            String varName = var.getNameAsString().toLowerCase();
            
            boolean looksLikeSecret = false;
            for (String keyword : SECRET_KEYWORDS) {
                if (varName.contains(keyword)) {
                    looksLikeSecret = true;
                    break;
                }
            }

            if (looksLikeSecret && var.getInitializer().isPresent()) {
                if (var.getInitializer().get() instanceof StringLiteralExpr literal) {
                    // Ignore empty or test-like values
                    String value = literal.getValue();
                    if (!value.isEmpty() && !value.equalsIgnoreCase("test") && !value.equalsIgnoreCase("dummy")) {
                        
                        issues.add(buildIssue(
                            scan, 
                            filePath, 
                            var.getBegin().isPresent() ? var.getBegin().get().line : 0, 
                            var.getBegin().isPresent() ? var.getBegin().get().column : 0, 
                            var.toString(), 
                            "Variable '" + varName + "' appears to contain a hardcoded plaintext secret."
                        ));
                    }
                }
            }
        }

        return issues;
    }
}
