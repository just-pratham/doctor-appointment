package com.capgemini.appointment.ai.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.capgemini.appointment.ai.entity.KnowledgeDocument;
import com.capgemini.appointment.ai.repository.KnowledgeDocumentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class KnowledgeDocumentService {

    private final KnowledgeDocumentRepository documentRepository;
    private final Path uploadDirectory;

    public KnowledgeDocumentService(
            KnowledgeDocumentRepository documentRepository,
            @Value("${app.documents.upload-dir:uploads}") String uploadDirectory) {
        this.documentRepository = documentRepository;
        this.uploadDirectory = Path.of(uploadDirectory).toAbsolutePath().normalize();
    }

    public KnowledgeDocument upload(MultipartFile file) {
        String fileName = getPdfFileName(file);
        validatePdf(file);

        Path storedFile = uploadDirectory.resolve(UUID.randomUUID() + ".pdf");

        try {
            Files.createDirectories(uploadDirectory);
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, storedFile);
            }

            KnowledgeDocument document = new KnowledgeDocument();
            document.setFileName(fileName);
            document.setUploadDate(LocalDateTime.now());
            document.setFileSize(file.getSize());
            document.setStorageFileName(storedFile.getFileName().toString());
            return documentRepository.save(document);
        } catch (IOException exception) {
            deleteStoredFile(storedFile, exception);
            throw new UncheckedIOException("Could not store uploaded document", exception);
        } catch (RuntimeException exception) {
            deleteStoredFile(storedFile, exception);
            throw exception;
        }
    }

    public List<KnowledgeDocument> getAllDocuments() {
        return documentRepository.findAll();
    }

    private String getPdfFileName(MultipartFile file) {
        if (file == null || file.isEmpty() || file.getOriginalFilename() == null) {
            throw new IllegalArgumentException("A PDF file is required");
        }

        String originalFileName = file.getOriginalFilename().replace('\\', '/');
        String fileName = originalFileName.substring(originalFileName.lastIndexOf('/') + 1);
        if (fileName.isBlank() || !fileName.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Only PDF files are accepted");
        }
        return fileName;
    }

    private void validatePdf(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            byte[] header = inputStream.readNBytes(5);
            if (!"%PDF-".equals(new String(header, StandardCharsets.US_ASCII))) {
                throw new IllegalArgumentException("The uploaded file is not a valid PDF");
            }
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not read uploaded document", exception);
        }
    }

    private void deleteStoredFile(Path storedFile, Throwable originalException) {
        try {
            Files.deleteIfExists(storedFile);
        } catch (IOException cleanupException) {
            originalException.addSuppressed(cleanupException);
        }
    }
}
