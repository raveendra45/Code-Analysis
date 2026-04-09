package com.inspector.service.report;

import com.inspector.domain.model.Issue;
import com.inspector.domain.model.Scan;
import com.inspector.exception.InspectorException;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.List;

@Slf4j
@Service
public class PdfGenerationService {

    public InputStream generatePdfReport(Scan scan, List<Issue> issues) {
        log.info("Generating PDF report for Scan ID: {}", scan.getId());
        
        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            
            // In a full production app, you would pass the data to Thymeleaf Context
            // And use springTemplateEngine.process("report-template", context) 
            // For MVP, we build a robust, clean HTML string manually or use a basic template mapping
            
            String html = generateBasicHtmlReport(scan, issues);

            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, null);
            builder.toStream(os);
            builder.run();

            return new ByteArrayInputStream(os.toByteArray());

        } catch (Exception e) {
            log.error("Failed to generate PDF", e);
            throw new InspectorException("Failed to generate PDF report", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private String generateBasicHtmlReport(Scan scan, List<Issue> issues) {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><head><style>")
          .append("body { font-family: sans-serif; color: #333; margin: 40px; }")
          .append("h1 { color: #2c3e50; border-bottom: 2px solid #3498db; padding-bottom: 10px; }")
          .append(".score-card { background: #f8f9fa; padding: 20px; border-radius: 8px; margin-bottom: 30px; }")
          .append(".issue { border-left: 4px solid #e74c3c; margin: 20px 0; padding: 10px 20px; background: #fff; box-shadow: 0 2px 4px rgba(0,0,0,0.05); }")
          .append(".critical { border-color: #e74c3c; }")
          .append(".high { border-color: #e67e22; }")
          .append(".medium { border-color: #f1c40f; }")
          .append(".low { border-color: #3498db; }")
          .append(".code { font-family: monospace; background: #eee; padding: 10px; border-radius: 4px; display: block; overflow-x: auto; }")
          .append("</style></head><body>");

        sb.append("<h1>Spring Boot Code Inspector Report</h1>")
          .append("<div class='score-card'>")
          .append("<h2>Project: ").append(scan.getProject().getName()).append("</h2>")
          .append("<p><strong>Score: </strong><span style='font-size: 24px; font-weight: bold;'>").append(scan.getOverallScore()).append("/100</span></p>")
          .append("<p><strong>Total Issues: </strong>").append(scan.getTotalIssues()).append("</p>")
          .append("<p><strong>Files Analyzed: </strong>").append(scan.getTotalFilesAnalyzed()).append("</p>")
          .append("</div>");

        sb.append("<h2>Detailed Findings</h2>");
        for (Issue issue : issues) {
            String sevClass = issue.getSeverity().name().toLowerCase();
            sb.append("<div class='issue ").append(sevClass).append("'>")
              .append("<h3>").append(issue.getRuleName()).append(" <span style='font-size:12px; color:#7f8c8d'>(").append(issue.getSeverity()).append(")</span></h3>")
              .append("<p><strong>File:</strong> ").append(issue.getFilePath()).append(" (Line ").append(issue.getLineNumber()).append(")</p>")
              .append("<p>").append(issue.getDescription()).append("</p>")
              .append("<h4>Recommendation:</h4>")
              .append("<p>").append(issue.getRecommendation()).append("</p>");
            
            if (issue.getCodeSnippet() != null) {
                sb.append("<h4>Code:</h4>")
                  .append("<span class='code'>").append(issue.getCodeSnippet().replace("<", "&lt;").replace(">", "&gt;")).append("</span>");
            }
            sb.append("</div>");
        }

        sb.append("</body></html>");
        return sb.toString();
    }
}
