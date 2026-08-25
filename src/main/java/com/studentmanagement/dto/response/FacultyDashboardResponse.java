package com.studentmanagement.dto.response;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FacultyDashboardResponse {
    private List<CourseResponse> assignedCourses;
    private Integer todaysClassesCount;
    private Long pendingAttendanceCount;
}
