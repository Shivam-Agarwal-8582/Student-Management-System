package com.studentmanagement.service;

import com.studentmanagement.dto.request.StudentRequest;
import com.studentmanagement.dto.response.StudentResponse;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface StudentService {
    StudentResponse createStudent(StudentRequest studentRequest);
    StudentResponse updateStudent(Long id, StudentRequest studentRequest);
    void deleteStudent(Long id);
    StudentResponse getStudentById(Long id);
    StudentResponse getStudentByEmail(String email);
    Page<StudentResponse> searchStudents(String search, Long departmentId, Integer semester, String status,
                                         int page, int size, String sortBy, String sortDir);
    List<StudentResponse> getAllStudentsList();
    StudentResponse uploadPhoto(Long id, MultipartFile file);
    byte[] exportStudentsToCsv();
    byte[] exportStudentsToExcel();
}
