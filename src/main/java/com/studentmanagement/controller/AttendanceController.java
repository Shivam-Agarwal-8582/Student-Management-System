package com.studentmanagement.controller;

import com.studentmanagement.dto.request.AttendanceRequest;
import com.studentmanagement.dto.response.ApiResponse;
import com.studentmanagement.dto.response.AttendanceResponse;
import com.studentmanagement.service.AttendanceService;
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
@RequestMapping("/api/attendance")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Attendance Module", description = "Endpoints for marking attendance, retrieving histories, and exporting reports")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping
    @Operation(summary = "Mark Attendance", description = "Logs a single attendance record for a student in a course. Accessible by FACULTY.")
@PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
        public ResponseEntity<ApiResponse<AttendanceResponse>> markAttendance(@Valid @RequestBody AttendanceRequest attendanceRequest) {
        AttendanceResponse attendance = attendanceService.markAttendance(attendanceRequest);
        ApiResponse<AttendanceResponse> response = ApiResponse.<AttendanceResponse>builder()
                .success(true)
                .message("Attendance marked successfully")
                .data(attendance)
                .build();
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/student/{id}")
    @Operation(summary = "View Attendance History", description = "Lists complete attendance records for a student. Accessible by ADMIN, FACULTY, and STUDENT.")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getAttendanceByStudent(@PathVariable Long id) {
        List<AttendanceResponse> records = attendanceService.getAttendanceByStudent(id);
        ApiResponse<List<AttendanceResponse>> response = ApiResponse.<List<AttendanceResponse>>builder()
                .success(true)
                .message("Attendance history retrieved successfully")
                .data(records)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/student/{id}/percentage")
    @Operation(summary = "Get Attendance Percentage", description = "Retrieves a student's total attendance percentage. Accessible by ADMIN, FACULTY, and STUDENT.")
    public ResponseEntity<ApiResponse<Double>> getAttendancePercentage(@PathVariable Long id) {
        Double percentage = attendanceService.getAttendancePercentage(id);
        ApiResponse<Double> response = ApiResponse.<Double>builder()
                .success(true)
                .message("Attendance percentage calculated successfully")
                .data(percentage)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/student/{id}/monthly-report")
    @Operation(summary = "Get Monthly Attendance Report", description = "Lists monthly attendance records for a student. Accessible by ADMIN, FACULTY, and STUDENT.")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getMonthlyAttendanceReport(
            @PathVariable Long id,
            @RequestParam("year") int year,
            @RequestParam("month") int month
    ) {
        List<AttendanceResponse> report = attendanceService.getMonthlyAttendanceReport(id, year, month);
        ApiResponse<List<AttendanceResponse>> response = ApiResponse.<List<AttendanceResponse>>builder()
                .success(true)
                .message("Monthly attendance report generated successfully")
                .data(report)
                .build();
        return ResponseEntity.ok(response);
    }
}
