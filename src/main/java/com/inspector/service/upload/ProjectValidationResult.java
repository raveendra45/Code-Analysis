package com.inspector.service.upload;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectValidationResult {
    private String springBootVersion;
    private String javaVersion;
    private boolean isMaven;
    private boolean isGradle;
}
