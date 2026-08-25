package com.studentmanagement.controller;

import com.studentmanagement.dto.response.*;
import com.studentmanagement.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Dashboard Module", description = "Endpoints for retrieving metric dashboards tailored for Admin, Student, or Faculty accounts")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/admin")
    @Operation(summary = "Admin Dashboard", description = "Aggregates totals of students, faculty, courses, attendance, and GPA. Accessible by ADMIN.")
@PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<ApiResponse<AdminDashboardResponse>> getAdminDashboard() {
        AdminDashboardResponse adminDash = dashboardService.getAdminDashboard();
        ApiResponse<AdminDashboardResponse> response = ApiResponse.<AdminDashboardResponse>builder()
                .success(true)
                .message("Admin dashboard retrieved successfully")
                .data(adminDash)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/student/{id}")
    @Operation(summary = "Student Dashboard", description = "Retrieves attendance percentage, enrolled courses, and grade sheet. Accessible by ADMIN and STUDENT.")
@PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
        public ResponseEntity<ApiResponse<StudentDashboardResponse>> getStudentDashboard(@PathVariable Long id) {
        StudentDashboardResponse studentDash = dashboardService.getStudentDashboard(id);
        ApiResponse<StudentDashboardResponse> response = ApiResponse.<StudentDashboardResponse>builder()
                .success(true)
                .message("Student dashboard retrieved successfully")
                .data(studentDash)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/faculty/{id}")
    @Operation(summary = "Faculty Dashboard", description = "Retrieves assigned courses, class count, and pending attendance count. Accessible by ADMIN and FACULTY.")
@PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
        public ResponseEntity<ApiResponse<FacultyDashboardResponse>> getFacultyDashboard(@PathVariable Long id) {
        FacultyDashboardResponse facultyDash = dashboardService.getFacultyDashboard(id);
        ApiResponse<FacultyDashboardResponse> response = ApiResponse.<FacultyDashboardResponse>builder()
                .success(true)
                .message("Faculty dashboard retrieved successfully")
                .data(facultyDash)
                .build();
        return ResponseEntity.ok(response);
    }
}
