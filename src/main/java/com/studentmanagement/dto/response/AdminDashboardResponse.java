package com.studentmanagement.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminDashboardResponse {
    private Long totalStudents;
    private Long totalFaculty;
    private Long totalCourses;
    private Double averageAttendance;
    private Double averageCgpa;
}
