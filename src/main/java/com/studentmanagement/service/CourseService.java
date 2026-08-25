package com.studentmanagement.service;

import com.studentmanagement.dto.request.CourseRequest;
import com.studentmanagement.dto.response.CourseResponse;
import com.studentmanagement.dto.response.StudentResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface CourseService {
    CourseResponse createCourse(CourseRequest courseRequest);
    CourseResponse updateCourse(Long id, CourseRequest courseRequest);
    void deleteCourse(Long id);
    CourseResponse getCourseById(Long id);
    Page<CourseResponse> searchCourses(String search, Long facultyId, Integer semester,
                                       int page, int size, String sortBy, String sortDir);
    CourseResponse assignFaculty(Long courseId, Long facultyId);
    CourseResponse assignStudents(Long courseId, List<Long> studentIds);
    List<StudentResponse> getEnrolledStudents(Long courseId);
}
