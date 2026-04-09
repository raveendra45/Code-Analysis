package com.inspector.service.upload;

import com.inspector.domain.enums.SourceType;
import com.inspector.domain.model.Project;
import com.inspector.domain.model.User;
import com.inspector.domain.repository.ProjectRepository;
import com.inspector.exception.InspectorException;
import com.inspector.exception.InvalidProjectException;
import com.inspector.service.storage.S3StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class UploadService {

    private final S3StorageService s3StorageService;
    private final GitHubCloneService gitHubCloneService;
    private final ProjectValidationService projectValidationService;
    private final ProjectRepository projectRepository;

    @Value("${app.analysis.temp-dir}")
    private String tempDirPath;

    @Transactional
    public Project processZipUpload(MultipartFile file, User user, String projectName) {
        if (file.isEmpty()) {
            throw new InvalidProjectException("Uploaded ZIP file is empty");
        }

        if (!file.getOriginalFilename().endsWith(".zip")) {
            throw new InvalidProjectException("Only .zip files are supported");
        }

        try {
            // 1. Save locally for immediate extraction & validation
            Path localZipFile = Files.createTempFile("upload-", ".zip");
            file.transferTo(localZipFile);

            // 2. Extract to temp dir, validate, then cleanup
            ProjectValidationResult validationResult = initializeAndValidateProject(localZipFile);

            // 3. Upload to S3 if valid
            String s3Key = "projects/" + user.getId() + "/" + UUID.randomUUID() + ".zip";
            try (InputStream is = Files.newInputStream(localZipFile)) {
                s3StorageService.uploadFile(s3Key, is, file.getSize(), "application/zip");
            }
            Files.deleteIfExists(localZipFile);

            // 4. Create Project Rec
            Project project = Project.builder()
                    .user(user)
                    .name(projectName)
                    .sourceType(SourceType.ZIP)
                    .s3Key(s3Key)
                    .springBootVersion(validationResult.getSpringBootVersion())
                    .javaVersion(validationResult.getJavaVersion())
                    .build();

            return projectRepository.save(project);

        } catch (IOException e) {
            log.error("Failed to process uploaded ZIP", e);
            throw new InspectorException("Failed to process ZIP file", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Transactional
    public Project processGitHubUrl(String githubUrl, User user, String projectName) {
        try {
            // 1. Download zip from Github
            InputStream gitHubZipStream = gitHubCloneService.downloadRepositoryZip(githubUrl);
            
            // 2. Save locally for extraction
            Path localZipFile = Files.createTempFile("github-", ".zip");
            Files.copy(gitHubZipStream, localZipFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            // 3. Extract and Validate
            ProjectValidationResult validationResult = initializeAndValidateProject(localZipFile);

            // 4. Create Project Rec (we don't persist GH zips to S3 to save space, we just store the URL)
            Files.deleteIfExists(localZipFile);

            Project project = Project.builder()
                    .user(user)
                    .name(projectName)
                    .sourceType(SourceType.GITHUB)
                    .sourceUrl(githubUrl)
                    .springBootVersion(validationResult.getSpringBootVersion())
                    .javaVersion(validationResult.getJavaVersion())
                    .build();

            return projectRepository.save(project);

        } catch (IOException e) {
            log.error("Failed to process GitHub URL", e);
            throw new InspectorException("Failed to process GitHub repository", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /** Helper to extract and validate a project ZIP. Deletes the extracted temp folder afterward. */
    private ProjectValidationResult initializeAndValidateProject(Path zipFilePath) throws IOException {
        Path extractDir = Paths.get(tempDirPath, UUID.randomUUID().toString());
        Files.createDirectories(extractDir);

        try {
            extractZip(zipFilePath, extractDir);
            return projectValidationService.validate(extractDir);
        } finally {
            // Cleanup the extracted files immediately. They will be re-extracted when analysis actually runs.
            FileUtils.deleteDirectory(extractDir.toFile());
        }
    }

    private void extractZip(Path zipFile, Path extractDir) throws IOException {
        try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(zipFile))) {
            ZipEntry zipEntry = zis.getNextEntry();
            while (zipEntry != null) {
                Path newFilePath = extractDir.resolve(zipEntry.getName());
                
                // Prevent Zip Slip vulnerability
                if (!newFilePath.normalize().startsWith(extractDir.normalize())) {
                    throw new InvalidProjectException("Bad zip entry: " + zipEntry.getName());
                }

                if (zipEntry.isDirectory()) {
                    Files.createDirectories(newFilePath);
                } else {
                    if (newFilePath.getParent() != null) {
                        Files.createDirectories(newFilePath.getParent());
                    }
                    try (OutputStream os = Files.newOutputStream(newFilePath)) {
                        zis.transferTo(os);
                    }
                }
                zipEntry = zis.getNextEntry();
            }
            zis.closeEntry();
        }
    }
}
