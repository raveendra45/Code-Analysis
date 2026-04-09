package com.inspector.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IssueResponse {
    private UUID id;
    private String ruleId;
    private String ruleName;
    private String category;
    private String severity;
    private String filePath;
    private int lineNumber;
    private int columnNumber;
    private String description;
    private String recommendation;
    private String codeSnippet;
}
