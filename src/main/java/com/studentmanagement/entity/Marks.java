package com.studentmanagement.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "marks", uniqueConstraints = {
        @UniqueConstraint(name = "uk_marks_student_course", columnNames = {"student_id", "course_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Marks extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(name = "internal_marks", nullable = false)
    private Double internalMarks;

    @Column(name = "external_marks", nullable = false)
    private Double externalMarks;

    @Column(name = "total_marks", nullable = false)
    private Double totalMarks;

    @Column(name = "grade", length = 5)
    private String grade;

    @Column(name = "gpa")
    private Double gpa;
}
