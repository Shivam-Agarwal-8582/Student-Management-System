package com.studentmanagement.controller;

import com.studentmanagement.dto.request.CourseRequest;
import com.studentmanagement.dto.response.ApiResponse;
import com.studentmanagement.dto.response.CourseResponse;
import com.studentmanagement.dto.response.StudentResponse;
import com.studentmanagement.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Course Module", description = "Endpoints for managing Course catalogs, assigning teachers, and enrolling students")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @PostMapping
    @Operation(summary = "Add a Course", description = "Creates a new Course catalog. Accessible by ADMIN.")
@PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<ApiResponse<CourseResponse>> createCourse(@Valid @RequestBody CourseRequest courseRequest) {
        CourseResponse course = courseService.createCourse(courseRequest);
        ApiResponse<CourseResponse> response = ApiResponse.<CourseResponse>builder()
                .success(true)
                .message("Course created successfully")
                .data(course)
                .build();
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a Course", description = "Updates course specifications. Accessible by ADMIN.")
@PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<ApiResponse<CourseResponse>> updateCourse(@PathVariable Long id, @Valid @RequestBody CourseRequest courseRequest) {
        CourseResponse course = courseService.updateCourse(id, courseRequest);
        ApiResponse<CourseResponse> response = ApiResponse.<CourseResponse>builder()
                .success(true)
                .message("Course updated successfully")
                .data(course)
                .build();
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a Course", description = "Deletes course catalog. Accessible by ADMIN.")
@PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<ApiResponse<Void>> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .success(true)
                .message("Course deleted successfully")
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Course by ID", description = "Retrieves course information. Accessible by ADMIN, FACULTY, and STUDENT.")
    public ResponseEntity<ApiResponse<CourseResponse>> getCourseById(@PathVariable Long id) {
        CourseResponse course = courseService.getCourseById(id);
        ApiResponse<CourseResponse> response = ApiResponse.<CourseResponse>builder()
                .success(true)
                .message("Course retrieved successfully")
                .data(course)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Search and Filter Courses", description = "Lists courses with search query, assigned faculty, semester, pagination, and sorting. Accessible by ADMIN, FACULTY, and STUDENT.")
    public ResponseEntity<ApiResponse<Page<CourseResponse>>> searchCourses(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "facultyId", required = false) Long facultyId,
            @RequestParam(value = "semester", required = false) Integer semester,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sortBy", defaultValue = "id") String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "asc") String sortDir
    ) {
        Page<CourseResponse> courses = courseService.searchCourses(search, facultyId, semester, page, size, sortBy, sortDir);
        ApiResponse<Page<CourseResponse>> response = ApiResponse.<Page<CourseResponse>>builder()
                .success(true)
                .message("Courses retrieved successfully")
                .data(courses)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/students")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    @Operation(summary = "List Enrolled Students", description = "Retrieves all students enrolled in a course. Accessible by ADMIN or FACULTY.")
    public ResponseEntity<ApiResponse<List<StudentResponse>>> getEnrolledStudents(@PathVariable Long id) {
        List<StudentResponse> students = courseService.getEnrolledStudents(id);
        ApiResponse<List<StudentResponse>> response = ApiResponse.<List<StudentResponse>>builder()
                .success(true)
                .message("Enrolled students retrieved successfully")
                .data(students)
                .build();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/assign-faculty")
    @Operation(summary = "Assign Faculty to Course", description = "Assigns a faculty teacher to lead a course. Accessible by ADMIN.")
@PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<ApiResponse<CourseResponse>> assignFaculty(
            @PathVariable Long id,
            @RequestParam("facultyId") Long facultyId
    ) {
        CourseResponse course = courseService.assignFaculty(id, facultyId);
        ApiResponse<CourseResponse> response = ApiResponse.<CourseResponse>builder()
                .success(true)
                .message("Faculty assigned to course successfully")
                .data(course)
                .build();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/assign-students")
    @Operation(summary = "Assign Students to Course", description = "Enrolls multiple students into a course. Accessible by ADMIN or FACULTY.")
@PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
        public ResponseEntity<ApiResponse<CourseResponse>> assignStudents(
            @PathVariable Long id,
            @RequestBody List<Long> studentIds
    ) {
        CourseResponse course = courseService.assignStudents(id, studentIds);
        ApiResponse<CourseResponse> response = ApiResponse.<CourseResponse>builder()
                .success(true)
                .message("Students enrolled in course successfully")
                .data(course)
                .build();
        return ResponseEntity.ok(response);
    }
}
