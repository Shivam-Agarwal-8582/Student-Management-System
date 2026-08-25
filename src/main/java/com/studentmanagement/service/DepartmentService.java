package com.studentmanagement.service;

import com.studentmanagement.dto.response.DepartmentResponse;

import java.util.List;

public interface DepartmentService {
    List<DepartmentResponse> getAllDepartments();
}
