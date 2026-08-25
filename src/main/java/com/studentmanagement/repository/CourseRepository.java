package com.studentmanagement.repository;

import com.studentmanagement.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    Optional<Course> findByCourseCode(String courseCode);
    boolean existsByCourseCode(String courseCode);
    List<Course> findByFacultyId(Long facultyId);

    @Query("SELECT c FROM Course c LEFT JOIN FETCH c.students WHERE c.id = :id")
    Optional<Course> findByIdWithStudents(@Param("id") Long id);

    @Query("SELECT c FROM Course c WHERE " +
           "(:search IS NULL OR TRIM(:search) = '' OR " +
           "LOWER(c.courseCode) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(c.courseName) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "(:facultyId IS NULL OR c.faculty.id = :facultyId) AND " +
           "(:semester IS NULL OR c.semester = :semester)")
    Page<Course> searchAndFilterCourses(
            @Param("search") String search,
            @Param("facultyId") Long facultyId,
            @Param("semester") Integer semester,
            Pageable pageable
    );

    @Query("SELECT c FROM Course c JOIN c.students s WHERE s.id = :studentId")
    List<Course> findCoursesByStudentId(@Param("studentId") Long studentId);

    @Query("SELECT COUNT(c) FROM Course c JOIN c.students s WHERE s.id = :studentId")
    Long countCoursesByStudentId(@Param("studentId") Long studentId);
}
