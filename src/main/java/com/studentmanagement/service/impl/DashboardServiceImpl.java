package com.studentmanagement.service.impl;

import com.studentmanagement.dto.response.*;
import com.studentmanagement.entity.Course;
import com.studentmanagement.entity.Faculty;
import com.studentmanagement.entity.Student;
import com.studentmanagement.exception.ResourceNotFoundException;
import com.studentmanagement.mapper.CourseMapper;
import com.studentmanagement.mapper.MarksMapper;
import com.studentmanagement.repository.*;
import com.studentmanagement.service.DashboardService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;
    private final CourseRepository courseRepository;
    private final AttendanceRepository attendanceRepository;
    private final MarksRepository marksRepository;
    private final CourseMapper courseMapper;
    private final MarksMapper marksMapper;

    public DashboardServiceImpl(StudentRepository studentRepository,
                                FacultyRepository facultyRepository,
                                CourseRepository courseRepository,
                                AttendanceRepository attendanceRepository,
                                MarksRepository marksRepository,
                                CourseMapper courseMapper,
                                MarksMapper marksMapper) {
        this.studentRepository = studentRepository;
        this.facultyRepository = facultyRepository;
        this.courseRepository = courseRepository;
        this.attendanceRepository = attendanceRepository;
        this.marksRepository = marksRepository;
        this.courseMapper = courseMapper;
        this.marksMapper = marksMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardResponse getAdminDashboard() {
        long totalStudents = studentRepository.count();
        long totalFaculty = facultyRepository.count();
        long totalCourses = courseRepository.count();
        Double avgAttendance = attendanceRepository.getAverageAttendance();
        Double avgCgpa = studentRepository.getAverageCgpa();

        return AdminDashboardResponse.builder()
                .totalStudents(totalStudents)
                .totalFaculty(totalFaculty)
                .totalCourses(totalCourses)
                .averageAttendance(avgAttendance != null ? avgAttendance : 0.0)
                .averageCgpa(avgCgpa != null ? avgCgpa : 0.0)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDashboardResponse getStudentDashboard(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));

        Double attendancePercent = attendanceRepository.getAttendancePercentageByStudentId(studentId);
        List<CourseResponse> enrolledCourses = courseRepository.findCoursesByStudentId(studentId).stream()
                .map(courseMapper::toResponse)
                .collect(Collectors.toList());

        List<MarksResponse> results = marksRepository.findByStudentId(studentId).stream()
                .map(marksMapper::toResponse)
                .collect(Collectors.toList());

        return StudentDashboardResponse.builder()
                .attendancePercentage(attendancePercent != null ? attendancePercent : 0.0)
                .currentSemester(student.getSemester())
                .enrolledCourses(enrolledCourses)
                .results(results)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public FacultyDashboardResponse getFacultyDashboard(Long facultyId) {
        Faculty faculty = facultyRepository.findById(facultyId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found with ID: " + facultyId));

        List<Course> courses = courseRepository.findByFacultyId(facultyId);
        List<CourseResponse> assignedCourses = courses.stream()
                .map(courseMapper::toResponse)
                .collect(Collectors.toList());

        LocalDate today = LocalDate.now();
        Long classesToday = attendanceRepository.countAttendanceMarkedByFacultyToday(facultyId, today);
        Long coursesWithAttendanceToday = attendanceRepository.countCoursesWithAttendanceMarkedByFacultyAndDate(facultyId, today);
        long pendingAttendance = Math.max(0, courses.size() - coursesWithAttendanceToday);

        return FacultyDashboardResponse.builder()
                .assignedCourses(assignedCourses)
                .todaysClassesCount(classesToday.intValue())
                .pendingAttendanceCount(pendingAttendance)
                .build();
    }
}
