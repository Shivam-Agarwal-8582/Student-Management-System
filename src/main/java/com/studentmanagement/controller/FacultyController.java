package com.studentmanagement.controller;

import com.studentmanagement.dto.request.FacultyRequest;
import com.studentmanagement.dto.response.ApiResponse;
import com.studentmanagement.dto.response.FacultyResponse;
import com.studentmanagement.service.FacultyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/faculty")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Faculty Module", description = "Endpoints for managing Faculty profiles and assignments")
public class FacultyController {

    private final FacultyService facultyService;

    public FacultyController(FacultyService facultyService) {
        this.facultyService = facultyService;
    }

    @PostMapping
    @Operation(summary = "Add a Faculty member", description = "Creates a new Faculty profile and user credentials. Accessible by ADMIN.")
@PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<ApiResponse<FacultyResponse>> createFaculty(@Valid @RequestBody FacultyRequest facultyRequest) {
        FacultyResponse faculty = facultyService.createFaculty(facultyRequest);
        ApiResponse<FacultyResponse> response = ApiResponse.<FacultyResponse>builder()
                .success(true)
                .message("Faculty created successfully")
                .data(faculty)
                .build();
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a Faculty member", description = "Updates faculty profile properties. Accessible by ADMIN.")
@PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<ApiResponse<FacultyResponse>> updateFaculty(@PathVariable Long id, @Valid @RequestBody FacultyRequest facultyRequest) {
        FacultyResponse faculty = facultyService.updateFaculty(id, facultyRequest);
        ApiResponse<FacultyResponse> response = ApiResponse.<FacultyResponse>builder()
                .success(true)
                .message("Faculty updated successfully")
                .data(faculty)
                .build();
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a Faculty member", description = "Deletes faculty profile and credentials. Accessible by ADMIN.")
@PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<ApiResponse<Void>> deleteFaculty(@PathVariable Long id) {
        facultyService.deleteFaculty(id);
        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .success(true)
                .message("Faculty deleted successfully")
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Faculty by ID", description = "Retrieves faculty profile details. Accessible by ADMIN and FACULTY.")
    public ResponseEntity<ApiResponse<FacultyResponse>> getFacultyById(@PathVariable Long id) {
        FacultyResponse faculty = facultyService.getFacultyById(id);
        ApiResponse<FacultyResponse> response = ApiResponse.<FacultyResponse>builder()
                .success(true)
                .message("Faculty retrieved successfully")
                .data(faculty)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Search and Filter Faculty", description = "Lists faculty members with search, department filtering, pagination, and sorting. Accessible by ADMIN and FACULTY.")
    public ResponseEntity<ApiResponse<Page<FacultyResponse>>> searchFaculty(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "departmentId", required = false) Long departmentId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sortBy", defaultValue = "id") String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "asc") String sortDir
    ) {
        Page<FacultyResponse> faculty = facultyService.searchFaculty(search, departmentId, page, size, sortBy, sortDir);
        ApiResponse<Page<FacultyResponse>> response = ApiResponse.<Page<FacultyResponse>>builder()
                .success(true)
                .message("Faculty retrieved successfully")
                .data(faculty)
                .build();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/assign-department")
    @Operation(summary = "Assign Faculty to Department", description = "Updates a faculty member's department field. Accessible by ADMIN.")
@PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<ApiResponse<FacultyResponse>> assignDepartment(
            @PathVariable Long id,
            @RequestParam("departmentId") Long departmentId
    ) {
        FacultyResponse faculty = facultyService.assignDepartment(id, departmentId);
        ApiResponse<FacultyResponse> response = ApiResponse.<FacultyResponse>builder()
                .success(true)
                .message("Faculty assigned to department successfully")
                .data(faculty)
                .build();
        return ResponseEntity.ok(response);
    }
}
