package com.studentmanagement.service.impl;

import com.studentmanagement.dto.request.MarksRequest;
import com.studentmanagement.dto.response.MarksResponse;
import com.studentmanagement.entity.Course;
import com.studentmanagement.entity.Marks;
import com.studentmanagement.entity.Student;
import com.studentmanagement.mapper.MarksMapper;
import com.studentmanagement.repository.CourseRepository;
import com.studentmanagement.repository.MarksRepository;
import com.studentmanagement.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MarksServiceImpl Unit Tests")
public class MarksServiceImplTest {

    @Mock
    private MarksRepository marksRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private CourseRepository courseRepository;

    // Use a real MarksMapper instance — it has no dependencies, no need to mock
    private final MarksMapper marksMapper = new MarksMapper();

    private MarksServiceImpl marksService;

    private Student student;
    private Course course;
    private MarksRequest marksRequest;

    @BeforeEach
    void setUp() {
        // Manually wire service with real mapper and mocked repos
        marksService = new MarksServiceImpl(marksRepository, studentRepository, courseRepository, marksMapper);

        student = new Student();
        student.setId(1L);
        student.setName("John Doe");
        student.setRollNumber("CS-001");
        student.setCgpa(0.0);

        course = new Course();
        course.setId(1L);
        course.setCourseCode("CS302");
        course.setCourseName("DBMS");

        marksRequest = MarksRequest.builder()
                .studentId(1L)
                .courseId(1L)
                .internalMarks(35.0)
                .externalMarks(55.0)
                .build();
    }

    @Test
    @DisplayName("Total 90 → Grade A, GPA 4.0")
    void uploadMarks_TotalNinety_ShouldAssignGradeA() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(marksRepository.findByStudentIdAndCourseId(1L, 1L)).thenReturn(Optional.empty());
        when(marksRepository.calculateGpaByStudentId(1L)).thenReturn(4.0);
        when(marksRepository.save(any(Marks.class))).thenAnswer(inv -> {
            Marks m = inv.getArgument(0);
            m.setId(1L);
            m.setStudent(student);
            m.setCourse(course);
            return m;
        });

        MarksResponse response = marksService.uploadMarks(marksRequest);

        assertNotNull(response);
        assertEquals(90.0, response.getTotalMarks());
        assertEquals("A",  response.getGrade());
        assertEquals(4.0,  response.getGpa());
        verify(studentRepository).save(student);
        assertEquals(4.0, student.getCgpa());
    }

    @Test
    @DisplayName("Total 85 → Grade B, GPA 3.0")
    void uploadMarks_TotalEightyFive_ShouldAssignGradeB() {
        marksRequest.setInternalMarks(30.0);
        marksRequest.setExternalMarks(55.0);   // total = 85

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(marksRepository.findByStudentIdAndCourseId(1L, 1L)).thenReturn(Optional.empty());
        when(marksRepository.calculateGpaByStudentId(1L)).thenReturn(3.0);
        when(marksRepository.save(any(Marks.class))).thenAnswer(inv -> {
            Marks m = inv.getArgument(0);
            m.setId(1L); m.setStudent(student); m.setCourse(course);
            return m;
        });

        MarksResponse response = marksService.uploadMarks(marksRequest);

        assertNotNull(response);
        assertEquals(85.0, response.getTotalMarks());
        assertEquals("B",  response.getGrade());
        assertEquals(3.0,  response.getGpa());
    }

    @Test
    @DisplayName("Total 30 → Grade F, GPA 0.0")
    void uploadMarks_TotalThirty_ShouldAssignGradeF() {
        marksRequest.setInternalMarks(10.0);
        marksRequest.setExternalMarks(20.0);   // total = 30

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(marksRepository.findByStudentIdAndCourseId(1L, 1L)).thenReturn(Optional.empty());
        when(marksRepository.calculateGpaByStudentId(1L)).thenReturn(0.0);
        when(marksRepository.save(any(Marks.class))).thenAnswer(inv -> {
            Marks m = inv.getArgument(0);
            m.setId(1L); m.setStudent(student); m.setCourse(course);
            return m;
        });

        MarksResponse response = marksService.uploadMarks(marksRequest);

        assertNotNull(response);
        assertEquals(30.0, response.getTotalMarks());
        assertEquals("F",  response.getGrade());
        assertEquals(0.0,  response.getGpa());
    }

    @Test
    @DisplayName("Existing marks record → should be updated in place, not duplicated")
    void uploadMarks_ExistingRecord_ShouldUpdateNotCreate() {
        Marks existing = new Marks();
        existing.setId(99L);
        existing.setStudent(student);
        existing.setCourse(course);
        existing.setInternalMarks(10.0);
        existing.setExternalMarks(40.0);
        existing.setTotalMarks(50.0);
        existing.setGrade("F");
        existing.setGpa(0.0);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(marksRepository.findByStudentIdAndCourseId(1L, 1L)).thenReturn(Optional.of(existing));
        when(marksRepository.calculateGpaByStudentId(1L)).thenReturn(4.0);
        when(marksRepository.save(any(Marks.class))).thenAnswer(inv -> inv.getArgument(0));

        MarksResponse response = marksService.uploadMarks(marksRequest);

        assertNotNull(response);
        assertEquals(99L, response.getId());   // same id → updated, not new row
        assertEquals("A",  response.getGrade());
        assertEquals(90.0, response.getTotalMarks());
        verify(marksRepository, times(1)).save(existing);
    }
}
