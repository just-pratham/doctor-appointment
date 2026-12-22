package com.capgemini.appointment.ai.controller;

import java.util.List;

import com.capgemini.appointment.ai.entity.KnowledgeDocument;
import com.capgemini.appointment.ai.service.PdfIngestionService;
import com.capgemini.appointment.ai.service.KnowledgeDocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/documents")
@Tag(name = "Knowledge Documents", description = "Upload and list FAQ knowledge documents")
public class KnowledgeDocumentController {

    private final KnowledgeDocumentService documentService;
    private final PdfIngestionService pdfIngestionService;

    public KnowledgeDocumentController(
            KnowledgeDocumentService documentService,
            PdfIngestionService pdfIngestionService) {
        this.documentService = documentService;
        this.pdfIngestionService = pdfIngestionService;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
            summary = "Upload a PDF document",
            description = "Stores a PDF in the local uploads directory and saves its metadata.")
    @ApiResponse(
            responseCode = "200",
            description = "Document uploaded successfully",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = UploadResponse.class),
                    examples = @ExampleObject(value = "{\"success\":true,\"message\":\"Document uploaded successfully\"}")))
    public ResponseEntity<UploadResponse> uploadDocument(
            @Parameter(
                    description = "PDF file to upload",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PDF_VALUE,
                            schema = @Schema(type = "string", format = "binary")))
            @RequestParam("file") MultipartFile file) {
        KnowledgeDocument document = documentService.upload(file);
        pdfIngestionService.ingest(document);
        return ResponseEntity.ok(new UploadResponse(true, "Document uploaded successfully"));
    }

    @GetMapping
    @Operation(summary = "List uploaded documents", description = "Returns metadata for all uploaded documents.")
    @ApiResponse(
            responseCode = "200",
            description = "Document metadata retrieved",
            content = @Content(schema = @Schema(implementation = KnowledgeDocument.class)))
    public ResponseEntity<List<KnowledgeDocument>> getAllDocuments() {
        return ResponseEntity.ok(documentService.getAllDocuments());
    }

    public record UploadResponse(boolean success, String message) {
    }
}
