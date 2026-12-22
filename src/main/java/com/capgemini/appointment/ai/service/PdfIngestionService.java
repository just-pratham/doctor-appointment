package com.capgemini.appointment.ai.service;

import java.nio.file.Path;
import java.util.List;

import com.capgemini.appointment.ai.entity.KnowledgeDocument;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;

@Service
public class PdfIngestionService {

    private final VectorStore vectorStore;
    private final Path uploadDirectory;
    private final TokenTextSplitter textSplitter = new TokenTextSplitter();

    public PdfIngestionService(
            VectorStore vectorStore,
            @Value("${app.documents.upload-dir:uploads}") String uploadDirectory) {
        this.vectorStore = vectorStore;
        this.uploadDirectory = Path.of(uploadDirectory).toAbsolutePath().normalize();
    }

    public void ingest(KnowledgeDocument knowledgeDocument) {
        Path pdfPath = uploadDirectory.resolve(knowledgeDocument.getStorageFileName()).normalize();
        if (!pdfPath.startsWith(uploadDirectory)) {
            throw new IllegalArgumentException("Invalid document storage path");
        }

        PagePdfDocumentReader pdfReader = new PagePdfDocumentReader(new FileSystemResource(pdfPath));
        List<Document> chunks = textSplitter.apply(pdfReader.get());
        chunks.forEach(chunk -> chunk.getMetadata().put("fileName", knowledgeDocument.getFileName()));
        vectorStore.add(chunks);
    }
}
