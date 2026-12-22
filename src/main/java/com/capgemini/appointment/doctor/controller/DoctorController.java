package com.capgemini.appointment.doctor.controller;

import java.util.List;
import java.util.UUID;

import com.capgemini.appointment.common.dto.ApiResponse;
import com.capgemini.appointment.doctor.entity.Doctor;
import com.capgemini.appointment.doctor.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/doctors")
@Tag(name = "Doctors", description = "Doctor management APIs")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @PostMapping
    @Operation(
            summary = "Create a doctor",
            description = "Adds a doctor to the directory.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = "{\"name\":\"John Smith\",\"specialization\":\"Cardiologist\",\"experience\":12}"))))
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "Doctor created",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Request validation failed",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    public ResponseEntity<ApiResponse<Doctor>> createDoctor(@Valid @RequestBody Doctor doctor) {
        Doctor createdDoctor = doctorService.createDoctor(doctor);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Doctor created successfully", createdDoctor));
    }

    @GetMapping
    @Operation(summary = "List doctors", description = "Returns all doctors in the directory.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Doctors retrieved",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    public ResponseEntity<ApiResponse<List<Doctor>>> getAllDoctors() {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Doctors retrieved successfully", doctorService.getAllDoctors()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a doctor", description = "Looks up a doctor by its UUID.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Doctor retrieved",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Doctor not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    public ResponseEntity<ApiResponse<Doctor>> getDoctorById(@PathVariable UUID id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Doctor retrieved successfully", doctorService.getDoctorById(id)));
    }

    @GetMapping("/search")
    @Operation(
            summary = "Search doctors by specialization",
            description = "Finds doctors whose specialization contains the supplied text, ignoring case.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Search completed",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    public ResponseEntity<ApiResponse<List<Doctor>>> searchDoctorsBySpecialization(
            @RequestParam String specialization) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Doctors retrieved successfully",
                doctorService.searchDoctorsBySpecialization(specialization)));
    }
}
