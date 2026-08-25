package com.studentmanagement.service.impl;

import com.studentmanagement.dto.request.AttendanceRequest;
import com.studentmanagement.dto.response.AttendanceResponse;
import com.studentmanagement.entity.Attendance;
import com.studentmanagement.entity.Course;
import com.studentmanagement.entity.Student;
import com.studentmanagement.exception.ResourceNotFoundException;
import com.studentmanagement.mapper.AttendanceMapper;
import com.studentmanagement.repository.AttendanceRepository;
import com.studentmanagement.repository.CourseRepository;
import com.studentmanagement.repository.StudentRepository;
import com.studentmanagement.service.AttendanceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final AttendanceMapper attendanceMapper;

    public AttendanceServiceImpl(AttendanceRepository attendanceRepository,
                                 StudentRepository studentRepository,
                                 CourseRepository courseRepository,
                                 AttendanceMapper attendanceMapper) {
        this.attendanceRepository = attendanceRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.attendanceMapper = attendanceMapper;
    }

    @Override
    @Transactional
    public AttendanceResponse markAttendance(AttendanceRequest attendanceRequest) {
        Student student = studentRepository.findById(attendanceRequest.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + attendanceRequest.getStudentId()));

        Course course = courseRepository.findById(attendanceRequest.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + attendanceRequest.getCourseId()));

        String status = attendanceRequest.getStatus().toUpperCase();

        // Upsert: re-marking the same student/course/day updates the existing record
        Attendance attendance = attendanceRepository
                .findByStudentIdAndCourseIdAndDate(student.getId(), course.getId(), attendanceRequest.getDate())
                .map(existing -> {
                    existing.setStatus(status);
                    return existing;
                })
                .orElseGet(() -> Attendance.builder()
                        .student(student)
                        .course(course)
                        .date(attendanceRequest.getDate())
                        .status(status)
                        .build());

        Attendance saved = attendanceRepository.save(attendance);
        return attendanceMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAttendanceByStudent(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found with ID: " + studentId);
        }
        return attendanceRepository.findByStudentId(studentId).stream()
                .map(attendanceMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Double getAttendancePercentage(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found with ID: " + studentId);
        }
        Double percentage = attendanceRepository.getAttendancePercentageByStudentId(studentId);
        return percentage != null ? percentage : 0.0;
    }

    @Override
    @Transactional(readOnly = true)
    public Double getAttendancePercentageByCourse(Long studentId, Long courseId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found with ID: " + studentId);
        }
        if (!courseRepository.existsById(courseId)) {
            throw new ResourceNotFoundException("Course not found with ID: " + courseId);
        }
        Double percentage = attendanceRepository.getAttendancePercentageByStudentIdAndCourseId(studentId, courseId);
        return percentage != null ? percentage : 0.0;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getMonthlyAttendanceReport(Long studentId, int year, int month) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found with ID: " + studentId);
        }

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.plusMonths(1).minusDays(1); // last day of month

        return attendanceRepository.findByStudentIdAndDateBetween(studentId, startDate, endDate).stream()
                .map(attendanceMapper::toResponse)
                .collect(Collectors.toList());
    }
}
