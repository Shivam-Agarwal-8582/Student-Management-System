package com.studentmanagement.mapper;

import com.studentmanagement.dto.response.AttendanceResponse;
import com.studentmanagement.entity.Attendance;
import org.springframework.stereotype.Component;

@Component
public class AttendanceMapper {

    public AttendanceResponse toResponse(Attendance attendance) {
        if (attendance == null) {
            return null;
        }

        return AttendanceResponse.builder()
                .id(attendance.getId())
                .studentId(attendance.getStudent() != null ? attendance.getStudent().getId() : null)
                .studentRollNumber(attendance.getStudent() != null ? attendance.getStudent().getRollNumber() : null)
                .studentName(attendance.getStudent() != null ? attendance.getStudent().getName() : null)
                .courseCode(attendance.getCourse() != null ? attendance.getCourse().getCourseCode() : null)
                .courseName(attendance.getCourse() != null ? attendance.getCourse().getCourseName() : null)
                .date(attendance.getDate())
                .status(attendance.getStatus())
                .build();
    }
}
