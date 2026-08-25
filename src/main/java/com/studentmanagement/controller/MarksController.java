package com.studentmanagement.controller;

import com.studentmanagement.dto.request.MarksRequest;
import com.studentmanagement.dto.response.ApiResponse;
import com.studentmanagement.dto.response.MarksResponse;
import com.studentmanagement.service.MarksService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/marks")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Marks Module", description = "Endpoints for uploading academic scores, retrieving reports, and calculating GPAs")
public class MarksController {

    private final MarksService marksService;

    public MarksController(MarksService marksService) {
        this.marksService = marksService;
    }

    @PostMapping
    @Operation(summary = "Upload Marks", description = "Saves or updates course grades for a student. Accessible by FACULTY.")
@PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
        public ResponseEntity<ApiResponse<MarksResponse>> uploadMarks(@Valid @RequestBody MarksRequest marksRequest) {
        MarksResponse marks = marksService.uploadMarks(marksRequest);
        ApiResponse<MarksResponse> response = ApiResponse.<MarksResponse>builder()
                .success(true)
                .message("Marks uploaded successfully")
                .data(marks)
                .build();
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/student/{id}")
    @Operation(summary = "View Student Marks", description = "Lists complete grades and GPA records for a student. Accessible by ADMIN, FACULTY, and STUDENT.")
    public ResponseEntity<ApiResponse<List<MarksResponse>>> getMarksByStudent(@PathVariable Long id) {
        List<MarksResponse> records = marksService.getMarksByStudent(id);
        ApiResponse<List<MarksResponse>> response = ApiResponse.<List<MarksResponse>>builder()
                .success(true)
                .message("Academic records retrieved successfully")
                .data(records)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/student/{id}/gpa")
    @Operation(summary = "Calculate GPA", description = "Calculates overall GPA for a student based on uploaded course marks. Accessible by ADMIN, FACULTY, and STUDENT.")
    public ResponseEntity<ApiResponse<Double>> calculateGpa(@PathVariable Long id) {
        Double gpa = marksService.calculateGpa(id);
        ApiResponse<Double> response = ApiResponse.<Double>builder()
                .success(true)
                .message("GPA calculated successfully")
                .data(gpa)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/student/{id}/semester-result")
    @Operation(summary = "View Semester Result", description = "Lists exam grades filtered by semester for a student. Accessible by ADMIN, FACULTY, and STUDENT.")
    public ResponseEntity<ApiResponse<List<MarksResponse>>> getSemesterResult(
            @PathVariable Long id,
            @RequestParam("semester") Integer semester
    ) {
        List<MarksResponse> records = marksService.getSemesterResult(id, semester);
        ApiResponse<List<MarksResponse>> response = ApiResponse.<List<MarksResponse>>builder()
                .success(true)
                .message("Semester results retrieved successfully")
                .data(records)
                .build();
        return ResponseEntity.ok(response);
    }
}
