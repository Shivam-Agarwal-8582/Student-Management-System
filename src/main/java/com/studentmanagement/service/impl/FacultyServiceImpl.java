package com.studentmanagement.service.impl;

import com.studentmanagement.dto.request.FacultyRequest;
import com.studentmanagement.dto.response.FacultyResponse;
import com.studentmanagement.entity.Department;
import com.studentmanagement.entity.Faculty;
import com.studentmanagement.entity.Role;
import com.studentmanagement.entity.User;
import com.studentmanagement.exception.DuplicateRecordException;
import com.studentmanagement.exception.ResourceNotFoundException;
import com.studentmanagement.mapper.FacultyMapper;
import com.studentmanagement.repository.DepartmentRepository;
import com.studentmanagement.repository.FacultyRepository;
import com.studentmanagement.repository.UserRepository;
import com.studentmanagement.service.FacultyService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FacultyServiceImpl implements FacultyService {

    private final FacultyRepository facultyRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final FacultyMapper facultyMapper;
    private final PasswordEncoder passwordEncoder;

    public FacultyServiceImpl(FacultyRepository facultyRepository,
                              UserRepository userRepository,
                              DepartmentRepository departmentRepository,
                              FacultyMapper facultyMapper,
                              PasswordEncoder passwordEncoder) {
        this.facultyRepository = facultyRepository;
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.facultyMapper = facultyMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public FacultyResponse createFaculty(FacultyRequest facultyRequest) {
        if (userRepository.existsByEmail(facultyRequest.getEmail())) {
            throw new DuplicateRecordException("Email " + facultyRequest.getEmail() + " is already taken.");
        }

        Department department = departmentRepository.findById(facultyRequest.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + facultyRequest.getDepartmentId()));

        String pass = facultyRequest.getPassword();
        if (pass == null || pass.trim().isEmpty()) {
            pass = "faculty@123"; // Default password
        }

        User user = User.builder()
                .email(facultyRequest.getEmail())
                .password(passwordEncoder.encode(pass))
                .role(Role.ROLE_FACULTY)
                .build();

        user = userRepository.save(user);

        Faculty faculty = Faculty.builder()
                .user(user)
                .name(facultyRequest.getName())
                .email(facultyRequest.getEmail())
                .phone(facultyRequest.getPhone())
                .qualification(facultyRequest.getQualification())
                .department(department)
                .build();

        Faculty savedFaculty = facultyRepository.save(faculty);
        return facultyMapper.toResponse(savedFaculty);
    }

    @Override
    @Transactional
    public FacultyResponse updateFaculty(Long id, FacultyRequest facultyRequest) {
        Faculty faculty = facultyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found with ID: " + id));

        if (!faculty.getEmail().equals(facultyRequest.getEmail()) && userRepository.existsByEmail(facultyRequest.getEmail())) {
            throw new DuplicateRecordException("Email " + facultyRequest.getEmail() + " is already taken.");
        }

        Department department = departmentRepository.findById(facultyRequest.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + facultyRequest.getDepartmentId()));

        User user = faculty.getUser();
        user.setEmail(facultyRequest.getEmail());
        if (facultyRequest.getPassword() != null && !facultyRequest.getPassword().trim().isEmpty()) {
            user.setPassword(passwordEncoder.encode(facultyRequest.getPassword()));
        }
        userRepository.save(user);

        faculty.setName(facultyRequest.getName());
        faculty.setEmail(facultyRequest.getEmail());
        faculty.setPhone(facultyRequest.getPhone());
        faculty.setQualification(facultyRequest.getQualification());
        faculty.setDepartment(department);

        Faculty updatedFaculty = facultyRepository.save(faculty);
        return facultyMapper.toResponse(updatedFaculty);
    }

    @Override
    @Transactional
    public void deleteFaculty(Long id) {
        Faculty faculty = facultyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found with ID: " + id));
        facultyRepository.delete(faculty);
    }

    @Override
    @Transactional(readOnly = true)
    public FacultyResponse getFacultyById(Long id) {
        Faculty faculty = facultyRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found with ID: " + id));
        return facultyMapper.toResponse(faculty);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FacultyResponse> searchFaculty(String search, Long departmentId, int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Faculty> facultyPage = facultyRepository.searchAndFilterFaculty(search, departmentId, pageable);
        return facultyPage.map(facultyMapper::toResponse);
    }

    @Override
    @Transactional
    public FacultyResponse assignDepartment(Long facultyId, Long departmentId) {
        Faculty faculty = facultyRepository.findById(facultyId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found with ID: " + facultyId));

        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + departmentId));

        faculty.setDepartment(department);
        Faculty updated = facultyRepository.save(faculty);
        return facultyMapper.toResponse(updated);
    }
}
