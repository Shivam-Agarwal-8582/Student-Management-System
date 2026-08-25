package com.studentmanagement.service.impl;

import com.studentmanagement.dto.response.DepartmentResponse;
import com.studentmanagement.repository.DepartmentRepository;
import com.studentmanagement.service.DepartmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentServiceImpl(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponse> getAllDepartments() {
        return departmentRepository.findAll().stream()
                .map(department -> DepartmentResponse.builder()
                        .id(department.getId())
                        .code(department.getCode())
                        .name(department.getName())
                        .build())
                .toList();
    }
}
