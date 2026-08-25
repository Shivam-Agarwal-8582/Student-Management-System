package com.studentmanagement.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarksResponse {
    private Long id;
    private Long studentId;
    private String studentRollNumber;
    private String studentName;
    private Long courseId;
    private String courseCode;
    private String courseName;
    private Integer semester;
    private Double internalMarks;
    private Double externalMarks;
    private Double totalMarks;
    private String grade;
    private Double gpa;
}
