package com.studentmanagement.repository;

import com.studentmanagement.entity.Marks;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MarksRepository extends JpaRepository<Marks, Long> {
    List<Marks> findByStudentId(Long studentId);
    Optional<Marks> findByStudentIdAndCourseId(Long studentId, Long courseId);

    @Query("SELECT m FROM Marks m JOIN FETCH m.course WHERE m.student.id = :studentId AND m.course.semester = :semester")
    List<Marks> findByStudentIdAndCourseSemester(@Param("studentId") Long studentId, @Param("semester") Integer semester);

    @Query("SELECT AVG(m.gpa) FROM Marks m WHERE m.student.id = :studentId")
    Double calculateGpaByStudentId(@Param("studentId") Long studentId);
}
