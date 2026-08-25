package com.studentmanagement.repository;

import com.studentmanagement.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findByStudentId(Long studentId);
    List<Attendance> findByStudentIdAndCourseId(Long studentId, Long courseId);
    List<Attendance> findByStudentIdAndDateBetween(Long studentId, LocalDate startDate, LocalDate endDate);
    Optional<Attendance> findByStudentIdAndCourseIdAndDate(Long studentId, Long courseId, LocalDate date);

    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN (SUM(CASE WHEN LOWER(a.status) = 'present' THEN 1.0 ELSE 0.0 END) * 100.0 / COUNT(a)) ELSE 0.0 END FROM Attendance a WHERE a.student.id = :studentId")
    Double getAttendancePercentageByStudentId(@Param("studentId") Long studentId);

    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN (SUM(CASE WHEN LOWER(a.status) = 'present' THEN 1.0 ELSE 0.0 END) * 100.0 / COUNT(a)) ELSE 0.0 END FROM Attendance a WHERE a.student.id = :studentId AND a.course.id = :courseId")
    Double getAttendancePercentageByStudentIdAndCourseId(@Param("studentId") Long studentId, @Param("courseId") Long courseId);

    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN (SUM(CASE WHEN LOWER(a.status) = 'present' THEN 1.0 ELSE 0.0 END) * 100.0 / COUNT(a)) ELSE 0.0 END FROM Attendance a")
    Double getAverageAttendance();

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.course.faculty.id = :facultyId AND a.date = :date")
    Long countAttendanceMarkedByFacultyToday(@Param("facultyId") Long facultyId, @Param("date") LocalDate date);

    @Query("SELECT COUNT(DISTINCT a.course.id) FROM Attendance a WHERE a.course.faculty.id = :facultyId AND a.date = :date")
    Long countCoursesWithAttendanceMarkedByFacultyAndDate(@Param("facultyId") Long facultyId, @Param("date") LocalDate date);
}
