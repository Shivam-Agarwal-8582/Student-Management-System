package com.studentmanagement.dto.response;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentDashboardResponse {
    private Double attendancePercentage;
    private Integer currentSemester;
    private List<CourseResponse> enrolledCourses;
    private List<MarksResponse> results;
}
