package com.studentmanagement.mapper;

import com.studentmanagement.dto.response.MarksResponse;
import com.studentmanagement.entity.Marks;
import org.springframework.stereotype.Component;

@Component
public class MarksMapper {

    public MarksResponse toResponse(Marks marks) {
        if (marks == null) {
            return null;
        }

        return MarksResponse.builder()
                .id(marks.getId())
                .studentId(marks.getStudent() != null ? marks.getStudent().getId() : null)
                .studentRollNumber(marks.getStudent() != null ? marks.getStudent().getRollNumber() : null)
                .studentName(marks.getStudent() != null ? marks.getStudent().getName() : null)
                .courseId(marks.getCourse() != null ? marks.getCourse().getId() : null)
                .courseCode(marks.getCourse() != null ? marks.getCourse().getCourseCode() : null)
                .courseName(marks.getCourse() != null ? marks.getCourse().getCourseName() : null)
                .semester(marks.getCourse() != null ? marks.getCourse().getSemester() : null)
                .internalMarks(marks.getInternalMarks())
                .externalMarks(marks.getExternalMarks())
                .totalMarks(marks.getTotalMarks())
                .grade(marks.getGrade())
                .gpa(marks.getGpa())
                .build();
    }
}
