package com.jubhub.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.regex.Pattern;

@Component
public class CandidateCvFileStorage {
    private static final Pattern FILE_KEY = Pattern.compile(
            "[0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12}\\.pdf");

    private final Path directory;

    public CandidateCvFileStorage(@Value("${jobhub.cv.storage-directory}") String directory) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
    }

    public void store(String fileKey, byte[] pdf) throws IOException {
        Path destination = resolve(fileKey);
        Files.createDirectories(directory);
        Path temporaryFile = Files.createTempFile(directory, "cv-", ".part");
        try {
            Files.write(temporaryFile, pdf);
            Files.move(temporaryFile, destination, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException failure) {
            try {
                Files.deleteIfExists(temporaryFile);
            } catch (IOException cleanupFailure) {
                failure.addSuppressed(cleanupFailure);
            }
            throw failure;
        }
    }

    public FileSystemResource load(String fileKey) throws IOException {
        Path path = resolve(fileKey);
        if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) {
            throw new NoSuchFileException(fileKey);
        }
        return new FileSystemResource(path);
    }

    public void delete(String fileKey) throws IOException {
        Files.deleteIfExists(resolve(fileKey));
    }

    private Path resolve(String fileKey) throws NoSuchFileException {
        if (fileKey == null || !FILE_KEY.matcher(fileKey).matches()) {
            throw new NoSuchFileException("CV file key is missing or invalid");
        }
        return directory.resolve(fileKey);
    }
}
