package com.studentmanagement.mapper;

import com.studentmanagement.dto.response.StudentResponse;
import com.studentmanagement.entity.Student;
import org.springframework.stereotype.Component;

@Component
public class StudentMapper {

    public StudentResponse toResponse(Student student) {
        if (student == null) {
            return null;
        }

        return StudentResponse.builder()
                .id(student.getId())
                .rollNumber(student.getRollNumber())
                .name(student.getName())
                .email(student.getEmail())
                .phone(student.getPhone())
                .dob(student.getDob())
                .gender(student.getGender())
                .address(student.getAddress())
                .departmentCode(student.getDepartment() != null ? student.getDepartment().getCode() : null)
                .departmentName(student.getDepartment() != null ? student.getDepartment().getName() : null)
                .semester(student.getSemester())
                .cgpa(student.getCgpa())
                .status(student.getStatus())
                .photo(student.getPhoto())
                .createdDate(student.getCreatedDate())
                .updatedDate(student.getUpdatedDate())
                .build();
    }
}
