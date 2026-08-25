package com.studentmanagement.service;

import com.studentmanagement.dto.request.FacultyRequest;
import com.studentmanagement.dto.response.FacultyResponse;
import org.springframework.data.domain.Page;

public interface FacultyService {
    FacultyResponse createFaculty(FacultyRequest facultyRequest);
    FacultyResponse updateFaculty(Long id, FacultyRequest facultyRequest);
    void deleteFaculty(Long id);
    FacultyResponse getFacultyById(Long id);
    Page<FacultyResponse> searchFaculty(String search, Long departmentId, int page, int size, String sortBy, String sortDir);
    FacultyResponse assignDepartment(Long facultyId, Long departmentId);
}
