package com.studentmanagement.repository;

import com.studentmanagement.entity.Faculty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FacultyRepository extends JpaRepository<Faculty, Long> {
    Optional<Faculty> findByEmail(String email);
    boolean existsByEmail(String email);

    @Query("SELECT f FROM Faculty f JOIN FETCH f.department JOIN FETCH f.user WHERE f.id = :id")
    Optional<Faculty> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT f FROM Faculty f WHERE " +
           "(:search IS NULL OR TRIM(:search) = '' OR " +
           "LOWER(f.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(f.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(f.qualification) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "(:departmentId IS NULL OR f.department.id = :departmentId)")
    Page<Faculty> searchAndFilterFaculty(
            @Param("search") String search,
            @Param("departmentId") Long departmentId,
            Pageable pageable
    );
}
