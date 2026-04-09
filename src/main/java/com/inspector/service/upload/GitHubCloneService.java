package com.inspector.service.upload;

import com.inspector.exception.InspectorException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.net.URI;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class GitHubCloneService {

    private static final Pattern GITHUB_URL_PATTERN = Pattern.compile("https://github\\.com/([^/]+)/([^/]+?)(?:\\.git)?/?$");

    public InputStream downloadRepositoryZip(String githubUrl) {
        Matcher matcher = GITHUB_URL_PATTERN.matcher(githubUrl);
        if (!matcher.matches()) {
            throw new InspectorException("Invalid GitHub repository URL. Must be in format: https://github.com/owner/repo", HttpStatus.BAD_REQUEST);
        }

        String owner = matcher.group(1);
        String repo = matcher.group(2);
        
        // GitHub provides a download link for the default branch ZIP
        String zipDownloadUrl = String.format("https://github.com/%s/%s/archive/HEAD.zip", owner, repo);
        
        log.info("Downloading GitHub repository ZIP from: {}", zipDownloadUrl);

        try {
            CloseableHttpClient httpClient = HttpClients.createDefault();
            HttpGet request = new HttpGet(new URI(zipDownloadUrl));
            // Setting Accept header to match typical browser headers to avoid 403s on public repos
            request.setHeader("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,*/*;q=0.8");
            
            CloseableHttpResponse response = httpClient.execute(request);
            
            int statusCode = response.getCode();
            if (statusCode == 200 || statusCode == 302) {
                return response.getEntity().getContent();
            } else if (statusCode == 404) {
                throw new InspectorException("GitHub repository not found or is private.", HttpStatus.NOT_FOUND);
            } else {
                throw new InspectorException("Failed to download repository from GitHub. Status code: " + statusCode, HttpStatus.INTERNAL_SERVER_ERROR);
            }
        } catch (InspectorException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error downloading from GitHub: {}", githubUrl, e);
            throw new InspectorException("Error communicating with GitHub", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
