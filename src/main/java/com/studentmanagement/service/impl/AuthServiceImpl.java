package com.studentmanagement.service.impl;

import com.studentmanagement.dto.request.LoginRequest;
import com.studentmanagement.dto.request.RegisterRequest;
import com.studentmanagement.dto.response.JwtResponse;
import com.studentmanagement.dto.response.MeResponse;
import com.studentmanagement.entity.*;
import com.studentmanagement.exception.BadRequestException;
import com.studentmanagement.exception.DuplicateRecordException;
import com.studentmanagement.exception.ResourceNotFoundException;
import com.studentmanagement.jwt.JwtUtils;
import com.studentmanagement.repository.*;
import com.studentmanagement.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder encoder;
    private final JwtUtils jwtUtils;

    // Constructor injection
    public AuthServiceImpl(AuthenticationManager authenticationManager,
                           UserRepository userRepository,
                           StudentRepository studentRepository,
                           FacultyRepository facultyRepository,
                           DepartmentRepository departmentRepository,
                           PasswordEncoder encoder,
                           JwtUtils jwtUtils) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.facultyRepository = facultyRepository;
        this.departmentRepository = departmentRepository;
        this.encoder = encoder;
        this.jwtUtils = jwtUtils;
    }

    @Override
    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        String role = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElseThrow(() -> new BadRequestException("User has no assigned authorities"));

        return JwtResponse.builder()
                .token(jwt)
                .email(loginRequest.getEmail())
                .role(role)
                .build();
    }

    @Override
    @Transactional
    public void registerUser(RegisterRequest registerRequest) {
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new DuplicateRecordException("Email is already in use!");
        }

        Role userRole;
        try {
            userRole = Role.valueOf("ROLE_" + registerRequest.getRole().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid role. Role must be FACULTY or STUDENT.");
        }
        if (userRole == Role.ROLE_ADMIN) {
            throw new BadRequestException("ADMIN accounts cannot be created via public registration");
        }

        // Create new user's account
        User user = User.builder()
                .email(registerRequest.getEmail())
                .password(encoder.encode(registerRequest.getPassword()))
                .role(userRole)
                .build();

        if (userRole == Role.ROLE_STUDENT) {
            if (registerRequest.getRollNumber() == null || registerRequest.getRollNumber().trim().isEmpty()) {
                throw new BadRequestException("Roll number is required for students");
            }
            if (studentRepository.existsByRollNumber(registerRequest.getRollNumber())) {
                throw new DuplicateRecordException("Roll number is already in use!");
            }
            if (registerRequest.getDob() == null) {
                throw new BadRequestException("Date of birth is required for students");
            }
            if (registerRequest.getGender() == null || registerRequest.getGender().trim().isEmpty()) {
                throw new BadRequestException("Gender is required for students");
            }
            if (registerRequest.getDepartmentId() == null) {
                throw new BadRequestException("Department ID is required for students");
            }

            Department department = departmentRepository.findById(registerRequest.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + registerRequest.getDepartmentId()));

            // Save user first (CascadeType.ALL on Student will take care, but we reference User in Student)
            user = userRepository.save(user);

            Student student = Student.builder()
                    .user(user)
                    .rollNumber(registerRequest.getRollNumber())
                    .name(registerRequest.getName())
                    .email(registerRequest.getEmail())
                    .phone(registerRequest.getPhone())
                    .dob(registerRequest.getDob())
                    .gender(registerRequest.getGender())
                    .address(registerRequest.getAddress())
                    .department(department)
                    .semester(registerRequest.getSemester() != null ? registerRequest.getSemester() : 1)
                    .cgpa(0.0)
                    .status("ACTIVE")
                    .build();

            studentRepository.save(student);

        } else if (userRole == Role.ROLE_FACULTY) {
            if (registerRequest.getDepartmentId() == null) {
                throw new BadRequestException("Department ID is required for faculty");
            }

            Department department = departmentRepository.findById(registerRequest.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + registerRequest.getDepartmentId()));

            user = userRepository.save(user);

            Faculty faculty = Faculty.builder()
                    .user(user)
                    .name(registerRequest.getName())
                    .email(registerRequest.getEmail())
                    .phone(registerRequest.getPhone())
                    .qualification(registerRequest.getQualification() != null ? registerRequest.getQualification() : "N/A")
                    .department(department)
                    .build();

            facultyRepository.save(faculty);

        } else {
            // ADMIN Role
            userRepository.save(user);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public MeResponse getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        Long studentId = null;
        Long facultyId = null;
        String name = null;
        String departmentCode = null;

        if (user.getRole() == Role.ROLE_STUDENT) {
            Student student = studentRepository.findByEmail(email).orElse(null);
            if (student != null) {
                studentId = student.getId();
                name = student.getName();
                departmentCode = student.getDepartment() != null ? student.getDepartment().getCode() : null;
            }
        } else if (user.getRole() == Role.ROLE_FACULTY) {
            Faculty faculty = facultyRepository.findByEmail(email).orElse(null);
            if (faculty != null) {
                facultyId = faculty.getId();
                name = faculty.getName();
                departmentCode = faculty.getDepartment() != null ? faculty.getDepartment().getCode() : null;
            }
        }

        return MeResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .role(user.getRole().name())
                .name(name)
                .studentId(studentId)
                .facultyId(facultyId)
                .departmentCode(departmentCode)
                .build();
    }
}
