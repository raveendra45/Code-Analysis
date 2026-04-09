package com.inspector.service.analysis;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.inspector.domain.enums.ScanStatus;
import com.inspector.domain.model.Issue;
import com.inspector.domain.model.Scan;
import com.inspector.domain.repository.IssueRepository;
import com.inspector.domain.repository.ScanRepository;
import com.inspector.service.analysis.rules.Rule;
import com.inspector.service.analysis.rules.RuleRegistry;
import com.inspector.util.FileUtils;
import com.inspector.util.MdcUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalysisOrchestrator {

    private final ScanRepository scanRepository;
    private final IssueRepository issueRepository;
    private final RuleRegistry ruleRegistry;

    @Value("${app.analysis.temp-dir}")
    private String tempDirPath;

    @Async
    @Transactional
    public void executeScanAsync(Scan scan, String projectZipWorkspaceDir) {
        MdcUtils.setTraceId(scan.getId().toString());
        MdcUtils.setUserId(scan.getProject().getUser().getId().toString());
        
        log.info("Starting async scan execution for Project: {}", scan.getProject().getId());
        
        scan.setStatus(ScanStatus.RUNNING);
        scan.setStartedAt(Instant.now());
        scanRepository.save(scan);

        try {
            Path workspace = Paths.get(projectZipWorkspaceDir);
            
            // Collect all .java files
            List<Path> javaFiles = findJavaFiles(workspace);
            scan.setTotalFilesAnalyzed(javaFiles.size());

            List<Rule> rules = ruleRegistry.getAllRules();
            List<Issue> allIssues = new ArrayList<>();

            // Parse and Analyze each file
            for (Path javaFile : javaFiles) {
                try {
                    CompilationUnit cu = StaticJavaParser.parse(javaFile);
                    String relativePath = workspace.relativize(javaFile).toString();
                    
                    for (Rule rule : rules) {
                        List<Issue> fieldIssues = rule.analyze(cu, relativePath, scan);
                        if (fieldIssues != null && !fieldIssues.isEmpty()) {
                            allIssues.addAll(fieldIssues);
                        }
                    }
                } catch (Exception e) {
                    log.warn("Failed to parse or analyze file: {}. Skipping.", javaFile, e);
                }
            }

            // Save issues quickly in batch
            issueRepository.saveAll(allIssues);
            
            updateScanMetrics(scan, allIssues);

            scan.setStatus(ScanStatus.COMPLETED);
            scan.setCompletedAt(Instant.now());

        } catch (Exception e) {
            log.error("Fatal error during scan execution", e);
            scan.setStatus(ScanStatus.FAILED);
            scan.setErrorMessage(e.getMessage());
            scan.setCompletedAt(Instant.now());
        } finally {
            // 1. Save final scan state
            scanRepository.save(scan);
            
            // 2. Resource Cleanup: Prevent disk overflow
            try {
                FileUtils.deleteDirectory(Paths.get(projectZipWorkspaceDir));
                log.info("Workspace cleaned up: {}", projectZipWorkspaceDir);
            } catch (Exception e) {
                log.warn("Non-fatal error during workspace cleanup: {}", e.getMessage());
            }

            // 3. Clear MDC context for thread reuse
            MdcUtils.clear();
        }
    }

    private List<Path> findJavaFiles(Path dir) throws IOException {
        try (Stream<Path> walk = Files.walk(dir)) {
            return walk
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .toList();
        }
    }

    private void updateScanMetrics(Scan scan, List<Issue> allIssues) {
        scan.setTotalIssues(allIssues.size());
        
        int crit = 0, high = 0, med = 0, low = 0;
        for (Issue issue : allIssues) {
            switch (issue.getSeverity()) {
                case CRITICAL -> crit++;
                case HIGH -> high++;
                case MEDIUM -> med++;
                case LOW -> low++;
                case INFO -> {} // No separate counter for INFO currently
            }
        }
        
        scan.setCriticalIssues(crit);
        scan.setHighIssues(high);
        scan.setMediumIssues(med);
        scan.setLowIssues(low);
        
        scan.computeScore();
    }
}
