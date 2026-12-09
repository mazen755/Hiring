package com.example.Hiring.Project.application.storage;

import com.example.Hiring.Project.config.CvProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CvStorageService {

    private static final Map<String, String> CONTENT_TYPES = Map.of(
            ".pdf", "application/pdf",
            ".doc", "application/msword",
            ".docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );

    private final CvProperties cvProperties;

    public StoredCv store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CV file is required");
        }
        if (file.getSize() > cvProperties.maxBytes()) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "CV file is too large");
        }

        String extension = extension(file.getOriginalFilename());
        String contentType = CONTENT_TYPES.get(extension);
        if (contentType == null || file.getContentType() == null
                || !file.getContentType().equalsIgnoreCase(contentType)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Supported CV types are PDF, DOC, and DOCX");
        }

        byte[] content;
        try {
            content = file.getBytes();
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not read CV file");
        }
        validateSignature(extension, content);

        Path root = storageRoot();
        String link = UUID.randomUUID() + extension;
        Path target = root.resolve(link).normalize();
        try {
            Files.createDirectories(root);
            Files.write(target, content);
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not store CV file");
        }
        return new StoredCv(link, extension, contentType);
    }

    public LoadedCv load(String link) {
        Path path = resolveExisting(link);
        String extension = extension(link);
        return new LoadedCv(new FileSystemResource(path), CONTENT_TYPES.get(extension));
    }

    public void delete(String link) {
        try {
            Files.deleteIfExists(resolve(link));
        } catch (IOException | InvalidPathException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not remove previous CV file");
        }
    }

    private Path resolveExisting(String link) {
        Path path = resolve(link);
        if (!Files.isRegularFile(path)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "CV file not found");
        }
        return path;
    }

    private Path resolve(String link) {
        if (link == null || link.isBlank() || link.contains("/") || link.contains("\\")
                || !CONTENT_TYPES.containsKey(extension(link))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "CV file not found");
        }
        Path root = storageRoot();
        Path path = root.resolve(link).normalize();
        if (!path.startsWith(root)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "CV file not found");
        }
        return path;
    }

    private Path storageRoot() {
        return Path.of(cvProperties.storageDir()).toAbsolutePath().normalize();
    }

    private String extension(String filename) {
        if (filename == null) {
            return "";
        }
        int dot = filename.lastIndexOf('.');
        return dot < 0 ? "" : filename.substring(dot).toLowerCase(Locale.ROOT);
    }

    private void validateSignature(String extension, byte[] content) {
        boolean valid = switch (extension) {
            case ".pdf" -> startsWith(content, "%PDF-".getBytes(StandardCharsets.US_ASCII));
            case ".doc" -> startsWith(content, new byte[]{(byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0,
                    (byte) 0xA1, (byte) 0xB1, 0x1A, (byte) 0xE1});
            case ".docx" -> startsWith(content, new byte[]{'P', 'K', 0x03, 0x04});
            default -> false;
        };
        if (!valid) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CV content does not match its file type");
        }
    }

    private boolean startsWith(byte[] content, byte[] prefix) {
        if (content.length < prefix.length) {
            return false;
        }
        for (int i = 0; i < prefix.length; i++) {
            if (content[i] != prefix[i]) {
                return false;
            }
        }
        return true;
    }

    public record StoredCv(String link, String extension, String contentType) {
    }

    public record LoadedCv(Resource resource, String contentType) {
    }
}
