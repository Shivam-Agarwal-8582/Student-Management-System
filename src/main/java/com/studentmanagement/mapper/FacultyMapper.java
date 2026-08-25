package com.studentmanagement.mapper;

import com.studentmanagement.dto.response.FacultyResponse;
import com.studentmanagement.entity.Faculty;
import org.springframework.stereotype.Component;

@Component
public class FacultyMapper {

    public FacultyResponse toResponse(Faculty faculty) {
        if (faculty == null) {
            return null;
        }

        return FacultyResponse.builder()
                .id(faculty.getId())
                .name(faculty.getName())
                .email(faculty.getEmail())
                .phone(faculty.getPhone())
                .qualification(faculty.getQualification())
                .departmentCode(faculty.getDepartment() != null ? faculty.getDepartment().getCode() : null)
                .departmentName(faculty.getDepartment() != null ? faculty.getDepartment().getName() : null)
                .createdDate(faculty.getCreatedDate())
                .build();
    }
}
