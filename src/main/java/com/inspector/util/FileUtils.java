package com.inspector.util;

import com.inspector.exception.InspectorException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

@Slf4j
public class FileUtils {

    /**
     * Recursively deletes a directory and its contents.
     * Safely handles large directories and avoids symlink loops.
     */
    public static void deleteDirectory(Path directory) {
        if (!Files.exists(directory)) return;

        try (Stream<Path> walk = Files.walk(directory)) {
            walk.sorted(Comparator.reverseOrder())
                .forEach(path -> {
                    try {
                        Files.delete(path);
                    } catch (IOException e) {
                        log.warn("Failed to delete file/dir at: {}", path, e);
                    }
                });
        } catch (IOException e) {
            log.error("Failed to delete directory: {}", directory, e);
            throw new InspectorException("Cleanup failed for temp directory: " + directory.getFileName(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
