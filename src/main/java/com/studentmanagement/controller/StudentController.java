package com.studentmanagement.controller;

import com.studentmanagement.dto.request.StudentRequest;
import com.studentmanagement.dto.response.ApiResponse;
import com.studentmanagement.dto.response.StudentResponse;
import com.studentmanagement.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/students")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Student Module", description = "Endpoints for managing Student profiles, search/filter, and reports")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    @Operation(summary = "Add a Student", description = "Creates a new Student profile and user credentials. Accessible by ADMIN.")
@PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<ApiResponse<StudentResponse>> createStudent(@Valid @RequestBody StudentRequest studentRequest) {
        StudentResponse student = studentService.createStudent(studentRequest);
        ApiResponse<StudentResponse> response = ApiResponse.<StudentResponse>builder()
                .success(true)
                .message("Student created successfully")
                .data(student)
                .build();
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a Student", description = "Updates student profile properties. Accessible by ADMIN.")
@PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<ApiResponse<StudentResponse>> updateStudent(@PathVariable Long id, @Valid @RequestBody StudentRequest studentRequest) {
        StudentResponse student = studentService.updateStudent(id, studentRequest);
        ApiResponse<StudentResponse> response = ApiResponse.<StudentResponse>builder()
                .success(true)
                .message("Student updated successfully")
                .data(student)
                .build();
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a Student", description = "Deletes student record and credentials. Accessible by ADMIN.")
@PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<ApiResponse<Void>> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .success(true)
                .message("Student deleted successfully")
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Student by ID", description = "Retrieves student profile details. Accessible by ADMIN, FACULTY, and STUDENT.")
    public ResponseEntity<ApiResponse<StudentResponse>> getStudentById(@PathVariable Long id) {
        StudentResponse student = studentService.getStudentById(id);
        ApiResponse<StudentResponse> response = ApiResponse.<StudentResponse>builder()
                .success(true)
                .message("Student retrieved successfully")
                .data(student)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Search and Filter Students", description = "List students with global search, department filters, pagination, and sorting. Accessible by ADMIN, FACULTY, and STUDENT.")
    public ResponseEntity<ApiResponse<Page<StudentResponse>>> searchStudents(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "departmentId", required = false) Long departmentId,
            @RequestParam(value = "semester", required = false) Integer semester,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sortBy", defaultValue = "id") String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "asc") String sortDir
    ) {
        Page<StudentResponse> students = studentService.searchStudents(search, departmentId, semester, status, page, size, sortBy, sortDir);
        ApiResponse<Page<StudentResponse>> response = ApiResponse.<Page<StudentResponse>>builder()
                .success(true)
                .message("Students retrieved successfully")
                .data(students)
                .build();
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/{id}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload Student Photo", description = "Uploads and assigns a student profile photo. Accessible by ADMIN.")
@PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<ApiResponse<StudentResponse>> uploadPhoto(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file
    ) {
        StudentResponse student = studentService.uploadPhoto(id, file);
        ApiResponse<StudentResponse> response = ApiResponse.<StudentResponse>builder()
                .success(true)
                .message("Photo uploaded successfully")
                .data(student)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/export/csv")
    @Operation(summary = "Export Students as CSV", description = "Downloads a CSV file of all students. Accessible by ADMIN.")
@PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
        public ResponseEntity<byte[]> exportCsv() {
        byte[] csvData = studentService.exportStudentsToCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=students.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csvData);
    }

    @GetMapping("/export/excel")
    @Operation(summary = "Export Students as Excel", description = "Downloads an Excel spreadsheet of all students. Accessible by ADMIN.")
@PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
        public ResponseEntity<byte[]> exportExcel() {
        byte[] excelData = studentService.exportStudentsToExcel();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=students.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excelData);
    }
}
