package com.studentmanagement.mapper;

import com.studentmanagement.dto.response.CourseResponse;
import com.studentmanagement.entity.Course;
import org.springframework.stereotype.Component;

@Component
public class CourseMapper {

    public CourseResponse toResponse(Course course) {
        if (course == null) {
            return null;
        }

        return CourseResponse.builder()
                .id(course.getId())
                .courseCode(course.getCourseCode())
                .courseName(course.getCourseName())
                .credits(course.getCredits())
                .semester(course.getSemester())
                .facultyId(course.getFaculty() != null ? course.getFaculty().getId() : null)
                .facultyName(course.getFaculty() != null ? course.getFaculty().getName() : null)
                .build();
    }
}
