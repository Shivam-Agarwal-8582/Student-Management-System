package com.studentmanagement.dto.response;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceResponse {
    private Long id;
    private Long studentId;
    private String studentRollNumber;
    private String studentName;
    private String courseCode;
    private String courseName;
    private LocalDate date;
    private String status;
}
