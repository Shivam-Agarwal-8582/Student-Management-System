package com.studentmanagement.service.impl;

import com.studentmanagement.dto.request.MarksRequest;
import com.studentmanagement.dto.response.MarksResponse;
import com.studentmanagement.entity.Course;
import com.studentmanagement.entity.Marks;
import com.studentmanagement.entity.Student;
import com.studentmanagement.exception.ResourceNotFoundException;
import com.studentmanagement.mapper.MarksMapper;
import com.studentmanagement.repository.CourseRepository;
import com.studentmanagement.repository.MarksRepository;
import com.studentmanagement.repository.StudentRepository;
import com.studentmanagement.service.MarksService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class MarksServiceImpl implements MarksService {

    private final MarksRepository marksRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final MarksMapper marksMapper;

    public MarksServiceImpl(MarksRepository marksRepository,
                            StudentRepository studentRepository,
                            CourseRepository courseRepository,
                            MarksMapper marksMapper) {
        this.marksRepository = marksRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.marksMapper = marksMapper;
    }

    @Override
    @Transactional
    public MarksResponse uploadMarks(MarksRequest marksRequest) {
        Student student = studentRepository.findById(marksRequest.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + marksRequest.getStudentId()));

        Course course = courseRepository.findById(marksRequest.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + marksRequest.getCourseId()));

        Double total = marksRequest.getInternalMarks() + marksRequest.getExternalMarks();
        String grade;
        Double gpa;

        if (total >= 90) {
            grade = "A";
            gpa = 4.0;
        } else if (total >= 80) {
            grade = "B";
            gpa = 3.0;
        } else if (total >= 70) {
            grade = "C";
            gpa = 2.0;
        } else if (total >= 60) {
            grade = "D";
            gpa = 1.0;
        } else {
            grade = "F";
            gpa = 0.0;
        }

        // Check if marks already exist for this student and course
        Optional<Marks> existingMarks = marksRepository.findByStudentIdAndCourseId(
                marksRequest.getStudentId(), marksRequest.getCourseId());

        Marks marks;
        if (existingMarks.isPresent()) {
            marks = existingMarks.get();
            marks.setInternalMarks(marksRequest.getInternalMarks());
            marks.setExternalMarks(marksRequest.getExternalMarks());
            marks.setTotalMarks(total);
            marks.setGrade(grade);
            marks.setGpa(gpa);
        } else {
            marks = Marks.builder()
                    .student(student)
                    .course(course)
                    .internalMarks(marksRequest.getInternalMarks())
                    .externalMarks(marksRequest.getExternalMarks())
                    .totalMarks(total)
                    .grade(grade)
                    .gpa(gpa)
                    .build();
        }

        Marks savedMarks = marksRepository.save(marks);

        // Update student CGPA dynamically
        Double updatedCgpa = marksRepository.calculateGpaByStudentId(student.getId());
        student.setCgpa(updatedCgpa != null ? updatedCgpa : 0.0);
        studentRepository.save(student);

        return marksMapper.toResponse(savedMarks);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MarksResponse> getMarksByStudent(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found with ID: " + studentId);
        }
        return marksRepository.findByStudentId(studentId).stream()
                .map(marksMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Double calculateGpa(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found with ID: " + studentId);
        }
        Double cgpa = marksRepository.calculateGpaByStudentId(studentId);
        return cgpa != null ? cgpa : 0.0;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MarksResponse> getSemesterResult(Long studentId, Integer semester) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found with ID: " + studentId);
        }
        return marksRepository.findByStudentIdAndCourseSemester(studentId, semester).stream()
                .map(marksMapper::toResponse)
                .collect(Collectors.toList());
    }
}
