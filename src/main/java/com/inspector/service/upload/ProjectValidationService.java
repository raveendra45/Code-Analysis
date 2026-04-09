package com.inspector.service.upload;

import com.inspector.exception.InvalidProjectException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

@Slf4j
@Service
public class ProjectValidationService {

    private static final Pattern POM_SPRING_BOOT_PATTERN = Pattern.compile("<artifactId>spring-boot-starter-parent</artifactId>\\s*<version>(.*?)</version>");
    private static final Pattern POM_JAVA_VERSION_PATTERN = Pattern.compile("<java\\.version>(.*?)</java\\.version>");

    private static final Pattern GRADLE_SPRING_BOOT_PATTERN = Pattern.compile("id\\s*['\"]org\\.springframework\\.boot['\"]\\s*version\\s*['\"](.*?)['\"]");
    private static final Pattern GRADLE_JAVA_VERSION_PATTERN = Pattern.compile("sourceCompatibility\\s*=\\s*['\"]?(.*?)['\"]?\\n");

    public ProjectValidationResult validate(Path projectRoot) {
        log.info("Validating project at {}", projectRoot);
        
        Optional<Path> buildFile = findBuildFile(projectRoot);
        if (buildFile.isEmpty()) {
            throw new InvalidProjectException("No pom.xml or build.gradle found. This doesn't look like a valid Maven/Gradle Spring Boot project.");
        }

        Path file = buildFile.get();
        String content = readBuildFile(file);
        
        ProjectValidationResult result = new ProjectValidationResult();
        
        if (file.getFileName().toString().equals("pom.xml")) {
            result.setMaven(true);
            result.setSpringBootVersion(extract(content, POM_SPRING_BOOT_PATTERN));
            result.setJavaVersion(extract(content, POM_JAVA_VERSION_PATTERN));
        } else {
            result.setGradle(true);
            result.setSpringBootVersion(extract(content, GRADLE_SPRING_BOOT_PATTERN));
            result.setJavaVersion(extract(content, GRADLE_JAVA_VERSION_PATTERN));
        }

        if (result.getSpringBootVersion() == null) {
            log.warn("Could not detect Spring Boot version. Is it definitely a Spring Boot project?");
            // We don't block analysis, but we record null
        }

        log.info("Validation complete: {}", result);
        return result;
    }

    private Optional<Path> findBuildFile(Path dir) {
        try (Stream<Path> walk = Files.walk(dir, 3)) {
            return walk
                    .filter(p -> p.getFileName().toString().equals("pom.xml") || p.getFileName().toString().equals("build.gradle"))
                    .findFirst();
        } catch (IOException e) {
            throw new InvalidProjectException("Failed to scan project files to find build descriptor");
        }
    }

    private String readBuildFile(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException e) {
            throw new InvalidProjectException("Failed to read build file: " + file.getFileName());
        }
    }

    private String extract(String text, Pattern pattern) {
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return null;
    }
}
