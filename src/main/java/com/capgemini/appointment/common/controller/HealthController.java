package com.capgemini.appointment.common.controller;

import java.util.Map;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "Health", description = "Application availability")
public class HealthController {

    @GetMapping("/health")
    @Operation(summary = "Check application health", description = "Returns UP when the application is running.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Application is running",
                    content = @Content(schema = @Schema(implementation = Map.class)))
    })
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
}
