package com.studentmanagement.controller;

import com.studentmanagement.dto.response.ApiResponse;
import com.studentmanagement.dto.response.DepartmentResponse;
import com.studentmanagement.service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
@Tag(name = "Department Module", description = "Endpoints for retrieving department reference data")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping
    @Operation(summary = "List All Departments", description = "Returns every department. Public so the registration form can populate the dropdown.")
    public ResponseEntity<ApiResponse<List<DepartmentResponse>>> getAllDepartments() {
        List<DepartmentResponse> departments = departmentService.getAllDepartments();
        ApiResponse<List<DepartmentResponse>> response = ApiResponse.<List<DepartmentResponse>>builder()
                .success(true)
                .message("Departments retrieved successfully")
                .data(departments)
                .build();
        return ResponseEntity.ok(response);
    }
}
