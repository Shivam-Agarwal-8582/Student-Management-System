package com.studentmanagement.service.impl;

import com.studentmanagement.dto.request.StudentRequest;
import com.studentmanagement.dto.response.StudentResponse;
import com.studentmanagement.entity.*;
import com.studentmanagement.exception.BadRequestException;
import com.studentmanagement.exception.DuplicateRecordException;
import com.studentmanagement.exception.ResourceNotFoundException;
import com.studentmanagement.mapper.StudentMapper;
import com.studentmanagement.repository.DepartmentRepository;
import com.studentmanagement.repository.StudentRepository;
import com.studentmanagement.repository.UserRepository;
import com.studentmanagement.service.StudentService;
import com.studentmanagement.util.CsvExportUtil;
import com.studentmanagement.util.ExcelExportUtil;
import com.studentmanagement.util.FileUploadUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final StudentMapper studentMapper;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.upload.dir}")
    private String uploadDir;

    // Constructor injection
    public StudentServiceImpl(StudentRepository studentRepository,
                              UserRepository userRepository,
                              DepartmentRepository departmentRepository,
                              StudentMapper studentMapper,
                              PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.studentMapper = studentMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public StudentResponse createStudent(StudentRequest studentRequest) {
        if (studentRepository.existsByRollNumber(studentRequest.getRollNumber())) {
            throw new DuplicateRecordException("Roll number " + studentRequest.getRollNumber() + " is already taken.");
        }
        if (userRepository.existsByEmail(studentRequest.getEmail())) {
            throw new DuplicateRecordException("Email " + studentRequest.getEmail() + " is already taken.");
        }

        Department department = departmentRepository.findById(studentRequest.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + studentRequest.getDepartmentId()));

        String pass = studentRequest.getPassword();
        if (pass == null || pass.trim().isEmpty()) {
            pass = studentRequest.getRollNumber() + "@123"; // Default password
        }

        User user = User.builder()
                .email(studentRequest.getEmail())
                .password(passwordEncoder.encode(pass))
                .role(Role.ROLE_STUDENT)
                .build();

        user = userRepository.save(user);

        Student student = Student.builder()
                .user(user)
                .rollNumber(studentRequest.getRollNumber())
                .name(studentRequest.getName())
                .email(studentRequest.getEmail())
                .phone(studentRequest.getPhone())
                .dob(studentRequest.getDob())
                .gender(studentRequest.getGender())
                .address(studentRequest.getAddress())
                .department(department)
                .semester(studentRequest.getSemester())
                .cgpa(0.0)
                .status(studentRequest.getStatus().toUpperCase())
                .build();

        Student savedStudent = studentRepository.save(student);
        return studentMapper.toResponse(savedStudent);
    }

    @Override
    @Transactional
    public StudentResponse updateStudent(Long id, StudentRequest studentRequest) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));

        // Check roll number unique if changed
        if (!student.getRollNumber().equals(studentRequest.getRollNumber()) &&
                studentRepository.existsByRollNumber(studentRequest.getRollNumber())) {
            throw new DuplicateRecordException("Roll number " + studentRequest.getRollNumber() + " is already taken.");
        }

        // Check email unique if changed
        if (!student.getEmail().equals(studentRequest.getEmail()) &&
                userRepository.existsByEmail(studentRequest.getEmail())) {
            throw new DuplicateRecordException("Email " + studentRequest.getEmail() + " is already taken.");
        }

        Department department = departmentRepository.findById(studentRequest.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + studentRequest.getDepartmentId()));

        // Update login user
        User user = student.getUser();
        user.setEmail(studentRequest.getEmail());
        if (studentRequest.getPassword() != null && !studentRequest.getPassword().trim().isEmpty()) {
            user.setPassword(passwordEncoder.encode(studentRequest.getPassword()));
        }
        userRepository.save(user);

        // Update student profile
        student.setRollNumber(studentRequest.getRollNumber());
        student.setName(studentRequest.getName());
        student.setEmail(studentRequest.getEmail());
        student.setPhone(studentRequest.getPhone());
        student.setDob(studentRequest.getDob());
        student.setGender(studentRequest.getGender());
        student.setAddress(studentRequest.getAddress());
        student.setDepartment(department);
        student.setSemester(studentRequest.getSemester());
        student.setStatus(studentRequest.getStatus().toUpperCase());

        Student updatedStudent = studentRepository.save(student);
        return studentMapper.toResponse(updatedStudent);
    }

    @Override
    @Transactional
    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
        studentRepository.delete(student);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        Student student = studentRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
        return studentMapper.toResponse(student);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentByEmail(String email) {
        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with email: " + email));
        return studentMapper.toResponse(student);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentResponse> searchStudents(String search, Long departmentId, Integer semester, String status,
                                                int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Student> studentsPage = studentRepository.searchAndFilterStudents(search, departmentId, semester, status, pageable);
        return studentsPage.map(studentMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudentsList() {
        return studentRepository.findAll().stream()
                .map(studentMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public StudentResponse uploadPhoto(Long id, MultipartFile file) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));

        try {
            String fileName = FileUploadUtil.saveFile(uploadDir, file);
            student.setPhoto(fileName);
            Student saved = studentRepository.save(student);
            return studentMapper.toResponse(saved);
        } catch (IOException e) {
            throw new BadRequestException("Could not upload photo: " + e.getMessage());
        }
    }

    @Override
    public byte[] exportStudentsToCsv() {
        List<StudentResponse> students = getAllStudentsList();
        try (StringWriter writer = new StringWriter()) {
            CsvExportUtil.writeStudentsToCsv(writer, students);
            return writer.toString().getBytes();
        } catch (IOException e) {
            throw new BadRequestException("CSV export failed: " + e.getMessage());
        }
    }

    @Override
    public byte[] exportStudentsToExcel() {
        List<StudentResponse> students = getAllStudentsList();
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            ExcelExportUtil.exportStudentsToExcel(outputStream, students);
            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new BadRequestException("Excel export failed: " + e.getMessage());
        }
    }
}
