package com.studentmanagement.dto.response;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentResponse {
    private Long id;
    private String rollNumber;
    private String name;
    private String email;
    private String phone;
    private LocalDate dob;
    private String gender;
    private String address;
    private String departmentCode;
    private String departmentName;
    private Integer semester;
    private Double cgpa;
    private String status;
    private String photo;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
}
