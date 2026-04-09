package com.inspector.service.report;

import com.inspector.domain.model.Issue;
import com.inspector.domain.model.Report;
import com.inspector.domain.model.Scan;
import com.inspector.domain.repository.IssueRepository;
import com.inspector.domain.repository.ReportRepository;
import com.inspector.domain.repository.ScanRepository;
import com.inspector.exception.ResourceNotFoundException;
import com.inspector.service.storage.S3StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;
    private final ScanRepository scanRepository;
    private final IssueRepository issueRepository;
    private final PdfGenerationService pdfGenerationService;
    private final S3StorageService s3StorageService;

    @Transactional
    public Report getOrCreatePdfReport(UUID scanId) {
        Scan scan = scanRepository.findById(scanId)
                .orElseThrow(() -> new ResourceNotFoundException("Scan", scanId.toString()));

        Optional<Report> existingReportOpt = reportRepository.findByScanIdAndFormat(scanId, "PDF");

        if (existingReportOpt.isPresent()) {
            Report existing = existingReportOpt.get();
            if (existing.isUrlValid()) {
                return existing;
            } else {
                // Regenerate just the presigned URL
                String newUrl = s3StorageService.generatePresignedUrl(existing.getS3Key());
                existing.setDownloadUrl(newUrl);
                existing.setExpiresAt(Instant.now().plus(60, ChronoUnit.MINUTES));
                return reportRepository.save(existing);
            }
        }

        // Generate brand new PDF
        List<Issue> issues = issueRepository.findByScanId(scanId);
        InputStream pdfStream = pdfGenerationService.generatePdfReport(scan, issues);
        
        // Approx pdf size — normally we'd buffer to temp file to get exact size, or stream directly
        long estimatedSize = 5 * 1024 * 1024; // 5MB estimate max for MVP PDF

        String s3Key = "reports/" + scan.getProject().getId() + "/" + scanId + ".pdf";
        s3StorageService.uploadFile(s3Key, pdfStream, estimatedSize, "application/pdf");

        String downloadUrl = s3StorageService.generatePresignedUrl(s3Key);

        Report report = Report.builder()
                .scan(scan)
                .format("PDF")
                .s3Key(s3Key)
                .downloadUrl(downloadUrl)
                .expiresAt(Instant.now().plus(60, ChronoUnit.MINUTES))
                .build();

        return reportRepository.save(report);
    }
}
