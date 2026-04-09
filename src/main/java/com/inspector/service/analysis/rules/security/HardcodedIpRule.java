package com.inspector.service.analysis.rules.security;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.StringLiteralExpr;
import com.inspector.domain.enums.IssueCategory;
import com.inspector.domain.enums.IssueSeverity;
import com.inspector.domain.model.Issue;
import com.inspector.domain.model.Scan;
import com.inspector.service.analysis.rules.Rule;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Component
public class HardcodedIpRule implements Rule {

    private static final String IPV4_REGEX = "^(?:[0-9]{1,3}\\.){3}[0-9]{1,3}$";
    private static final Pattern IPV4_PATTERN = Pattern.compile(IPV4_REGEX);

    @Override
    public String getId() { return "SB-SEC-006"; }

    @Override
    public String getName() { return "Hardcoded IP Address Detected"; }

    @Override
    public IssueCategory getCategory() { return IssueCategory.SECURITY; }

    @Override
    public IssueSeverity getSeverity() { return IssueSeverity.MEDIUM; }

    @Override
    public String getRecommendation() {
        return "Move hardcoded IP addresses to environmental configuration (application.yml or .env). Using hardcoded IPs makes the application brittle and harder to secure/rotate.";
    }

    @Override
    public List<Issue> analyze(CompilationUnit cu, String filePath, Scan scan) {
        List<Issue> issues = new ArrayList<>();

        List<StringLiteralExpr> strings = cu.findAll(StringLiteralExpr.class);

        for (StringLiteralExpr str : strings) {
            String value = str.getValue();
            if (IPV4_PATTERN.matcher(value).matches() && !value.equals("127.0.0.1") && !value.equals("0.0.0.0")) {
                issues.add(buildIssue(
                        scan, 
                        filePath, 
                        str.getBegin().isPresent() ? str.getBegin().get().line : 0, 
                        str.getBegin().isPresent() ? str.getBegin().get().column : 0, 
                        value, 
                        "Hardcoded IP address detected. This should be externalized for better security and maintainability."
                ));
            }
        }

        return issues;
    }
}
