package com.studentmanagement.repository;

import com.studentmanagement.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByRollNumber(String rollNumber);
    Optional<Student> findByEmail(String email);
    boolean existsByRollNumber(String rollNumber);
    boolean existsByEmail(String email);

    @Query("SELECT s FROM Student s JOIN FETCH s.department JOIN FETCH s.user WHERE s.id = :id")
    Optional<Student> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT s FROM Student s WHERE " +
           "(:search IS NULL OR TRIM(:search) = '' OR " +
           "LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.rollNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.department.code) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "(:departmentId IS NULL OR s.department.id = :departmentId) AND " +
           "(:semester IS NULL OR s.semester = :semester) AND " +
           "(:status IS NULL OR TRIM(:status) = '' OR LOWER(s.status) = LOWER(:status))")
    Page<Student> searchAndFilterStudents(
            @Param("search") String search,
            @Param("departmentId") Long departmentId,
            @Param("semester") Integer semester,
            @Param("status") String status,
            Pageable pageable
    );

    @Query("SELECT AVG(s.cgpa) FROM Student s WHERE s.cgpa IS NOT NULL")
    Double getAverageCgpa();
}
