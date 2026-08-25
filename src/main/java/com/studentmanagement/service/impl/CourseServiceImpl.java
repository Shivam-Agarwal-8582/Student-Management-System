package com.studentmanagement.service.impl;

import com.studentmanagement.dto.request.CourseRequest;
import com.studentmanagement.dto.response.CourseResponse;
import com.studentmanagement.dto.response.StudentResponse;
import com.studentmanagement.entity.Course;
import com.studentmanagement.entity.Faculty;
import com.studentmanagement.entity.Student;
import com.studentmanagement.exception.DuplicateRecordException;
import com.studentmanagement.exception.ResourceNotFoundException;
import com.studentmanagement.mapper.CourseMapper;
import com.studentmanagement.mapper.StudentMapper;
import com.studentmanagement.repository.CourseRepository;
import com.studentmanagement.repository.FacultyRepository;
import com.studentmanagement.repository.StudentRepository;
import com.studentmanagement.service.CourseService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final FacultyRepository facultyRepository;
    private final StudentRepository studentRepository;
    private final CourseMapper courseMapper;
    private final StudentMapper studentMapper;

    public CourseServiceImpl(CourseRepository courseRepository,
                             FacultyRepository facultyRepository,
                             StudentRepository studentRepository,
                             CourseMapper courseMapper,
                             StudentMapper studentMapper) {
        this.courseRepository = courseRepository;
        this.facultyRepository = facultyRepository;
        this.studentRepository = studentRepository;
        this.courseMapper = courseMapper;
        this.studentMapper = studentMapper;
    }

    @Override
    @Transactional
    public CourseResponse createCourse(CourseRequest courseRequest) {
        if (courseRepository.existsByCourseCode(courseRequest.getCourseCode())) {
            throw new DuplicateRecordException("Course code " + courseRequest.getCourseCode() + " is already taken.");
        }

        Faculty faculty = null;
        if (courseRequest.getFacultyId() != null) {
            faculty = facultyRepository.findById(courseRequest.getFacultyId())
                    .orElseThrow(() -> new ResourceNotFoundException("Faculty not found with ID: " + courseRequest.getFacultyId()));
        }

        Course course = Course.builder()
                .courseCode(courseRequest.getCourseCode().toUpperCase())
                .courseName(courseRequest.getCourseName())
                .credits(courseRequest.getCredits())
                .semester(courseRequest.getSemester())
                .faculty(faculty)
                .build();

        Course saved = courseRepository.save(course);
        return courseMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public CourseResponse updateCourse(Long id, CourseRequest courseRequest) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + id));

        if (!course.getCourseCode().equalsIgnoreCase(courseRequest.getCourseCode()) &&
                courseRepository.existsByCourseCode(courseRequest.getCourseCode())) {
            throw new DuplicateRecordException("Course code " + courseRequest.getCourseCode() + " is already taken.");
        }

        Faculty faculty = null;
        if (courseRequest.getFacultyId() != null) {
            faculty = facultyRepository.findById(courseRequest.getFacultyId())
                    .orElseThrow(() -> new ResourceNotFoundException("Faculty not found with ID: " + courseRequest.getFacultyId()));
        }

        course.setCourseCode(courseRequest.getCourseCode().toUpperCase());
        course.setCourseName(courseRequest.getCourseName());
        course.setCredits(courseRequest.getCredits());
        course.setSemester(courseRequest.getSemester());
        course.setFaculty(faculty);

        Course updated = courseRepository.save(course);
        return courseMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteCourse(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + id));
        courseRepository.delete(course);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseResponse getCourseById(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + id));
        return courseMapper.toResponse(course);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CourseResponse> searchCourses(String search, Long facultyId, Integer semester, int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Course> coursePage = courseRepository.searchAndFilterCourses(search, facultyId, semester, pageable);
        return coursePage.map(courseMapper::toResponse);
    }

    @Override
    @Transactional
    public CourseResponse assignFaculty(Long courseId, Long facultyId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + courseId));

        Faculty faculty = facultyRepository.findById(facultyId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found with ID: " + facultyId));

        course.setFaculty(faculty);
        Course updated = courseRepository.save(course);
        return courseMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public CourseResponse assignStudents(Long courseId, List<Long> studentIds) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + courseId));

        List<Student> students = studentRepository.findAllById(studentIds);
        if (students.size() != studentIds.size()) {
            throw new ResourceNotFoundException("One or more student IDs are invalid");
        }

        course.setStudents(new HashSet<>(students));
        Course updated = courseRepository.save(course);
        return courseMapper.toResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponse> getEnrolledStudents(Long courseId) {
        Course course = courseRepository.findByIdWithStudents(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + courseId));

        return course.getStudents().stream()
                .map(studentMapper::toResponse)
                .sorted(java.util.Comparator.comparing(StudentResponse::getRollNumber,
                        java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder())))
                .toList();
    }
}
