package com.inspector.service.analysis.rules.security;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.stmt.ExpressionStmt;
import com.inspector.domain.enums.IssueCategory;
import com.inspector.domain.enums.IssueSeverity;
import com.inspector.domain.model.Issue;
import com.inspector.domain.model.Scan;
import com.inspector.service.analysis.rules.Rule;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class InsecureSecurityConfigRule implements Rule {

    @Override
    public String getId() { return "SB-SEC-003"; }

    @Override
    public String getName() { return "Potentially Insecure Security Configuration (permitAll)"; }

    @Override
    public IssueCategory getCategory() { return IssueCategory.SECURITY; }

    @Override
    public IssueSeverity getSeverity() { return IssueSeverity.MEDIUM; }

    @Override
    public String getRecommendation() {
        return "Verify that permitAll() is only used for intended public endpoints (login, register, static assets). Never permitAll() on entire API subpaths like /api/v1/** unless strictly necessary.";
    }

    @Override
    public List<Issue> analyze(CompilationUnit cu, String filePath, Scan scan) {
        List<Issue> issues = new ArrayList<>();

        if (!filePath.toLowerCase().contains("securityconfig")) return issues;

        List<MethodCallExpr> permitAllCalls = cu.findAll(MethodCallExpr.class, m -> m.getNameAsString().equals("permitAll"));

        for (MethodCallExpr call : permitAllCalls) {
            // Find the parent call chain for requestMatchers
            call.getParentNode().ifPresent(parent -> {
                String chain = parent.toString();
                if (chain.contains("requestMatchers") && (chain.contains("/**") || chain.contains("/api/"))) {
                     issues.add(buildIssue(
                            scan, 
                            filePath, 
                            call.getBegin().isPresent() ? call.getBegin().get().line : 0, 
                            call.getBegin().isPresent() ? call.getBegin().get().column : 0, 
                            "HttpSecurity configuration: " + chain, 
                            "Broadcast permitAll() detected on a primary API path. Verify this is not exposing sensitive data."
                     ));
                }
            });
        }

        return issues;
    }
}
