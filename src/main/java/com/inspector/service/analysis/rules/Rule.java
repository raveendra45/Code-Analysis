package com.inspector.service.analysis.rules;

import com.github.javaparser.ast.CompilationUnit;
import com.inspector.domain.enums.IssueCategory;
import com.inspector.domain.enums.IssueSeverity;
import com.inspector.domain.model.Issue;
import com.inspector.domain.model.Scan;

import java.util.List;

public interface Rule {
    
    /** E.g. "SB-SEC-001" */
    String getId();
    
    /** E.g. "Hardcoded Secret" */
    String getName();
    
    IssueCategory getCategory();
    
    IssueSeverity getSeverity();
    
    /** Actionable recommendation string */
    String getRecommendation();

    /** Core analysis method. Returns discovered issues in the AST. */
    List<Issue> analyze(CompilationUnit cu, String filePath, Scan scan);

    /** Helper to build the final Issue entity consistently */
    default Issue buildIssue(Scan scan, String filePath, int line, int column, String snippet, String specificDescription) {
        return Issue.builder()
                .scan(scan)
                .ruleId(getId())
                .ruleName(getName())
                .category(getCategory())
                .severity(getSeverity())
                .filePath(filePath)
                .lineNumber(line)
                .columnNumber(column)
                .codeSnippet(snippet != null ? (snippet.length() > 990 ? snippet.substring(0, 990) + "..." : snippet) : null)
                .description(specificDescription)
                .recommendation(getRecommendation())
                .build();
    }
}
