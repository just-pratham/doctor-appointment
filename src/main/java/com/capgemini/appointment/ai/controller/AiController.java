package com.capgemini.appointment.ai.controller;

import com.capgemini.appointment.ai.dto.AiRequest;
import com.capgemini.appointment.ai.dto.AiResponse;
import com.capgemini.appointment.ai.service.AiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
@Tag(name = "AI FAQ", description = "Ask questions and receive answers from the configured AI model")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/ask")
    @Operation(
            summary = "Ask a question",
            description = "Sends a question to the configured OpenAI chat model and returns its answer.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = "{\"question\":\"What is a cardiologist?\"}"))))
    @ApiResponse(
            responseCode = "200",
            description = "Question answered",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = AiResponse.class),
                    examples = @ExampleObject(value = "{\"answer\":\"A cardiologist is a doctor who specializes in the heart and blood vessels.\"}")))
    public ResponseEntity<AiResponse> ask(@RequestBody AiRequest request) {
        return ResponseEntity.ok(new AiResponse(aiService.ask(request.question())));
    }

    @PostMapping("/faq")
    @Operation(
            summary = "Ask a document-based FAQ",
            description = "Searches uploaded PDF content and answers using the most relevant passages.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = "{\"question\":\"Can I cancel my appointment?\"}"))))
    @ApiResponse(
            responseCode = "200",
            description = "FAQ answered using uploaded documents",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = AiResponse.class),
                    examples = @ExampleObject(value = "{\"answer\":\"According to the uploaded documents, ...\"}")))
    public ResponseEntity<AiResponse> answerFaq(@RequestBody AiRequest request) {
        return ResponseEntity.ok(new AiResponse(aiService.answerFaq(request.question())));
    }
}
