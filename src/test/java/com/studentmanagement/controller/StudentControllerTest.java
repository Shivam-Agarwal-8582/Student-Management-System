package com.studentmanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.studentmanagement.dto.request.StudentRequest;
import com.studentmanagement.dto.response.StudentResponse;
import com.studentmanagement.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentService studentService;

    private ObjectMapper objectMapper;
    private StudentRequest studentRequest;
    private StudentResponse studentResponse;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        studentRequest = StudentRequest.builder()
                .rollNumber("CS-2026-001")
                .name("John Doe")
                .email("john.doe.test@test.com")
                .phone("+1234567890")
                .dob(LocalDate.of(2004, 5, 15))
                .gender("MALE")
                .address("123 Main St")
                .departmentId(1L)
                .semester(4)
                .status("ACTIVE")
                .password("password123")
                .build();

        studentResponse = StudentResponse.builder()
                .id(1L)
                .rollNumber("CS-2026-001")
                .name("John Doe")
                .email("john.doe.test@test.com")
                .phone("+1234567890")
                .dob(LocalDate.of(2004, 5, 15))
                .gender("MALE")
                .address("123 Main St")
                .departmentCode("CS")
                .departmentName("Computer Science")
                .semester(4)
                .cgpa(3.8)
                .status("ACTIVE")
                .build();
    }

    @Test
    @WithMockUser(username = "admin@test.com", roles = {"ADMIN"})
    void createStudent_ValidRequest_ReturnsCreated() throws Exception {
        when(studentService.createStudent(any(StudentRequest.class))).thenReturn(studentResponse);

        mockMvc.perform(post("/api/students")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(studentRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Student created successfully"))
                .andExpect(jsonPath("$.data.rollNumber").value("CS-2026-001"));

        verify(studentService, times(1)).createStudent(any(StudentRequest.class));
    }

    @Test
    @WithMockUser(username = "admin@test.com", roles = {"ADMIN"})
    void createStudent_InvalidName_ReturnsBadRequest() throws Exception {
        studentRequest.setName("");

        mockMvc.perform(post("/api/students")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(studentRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"));

        verify(studentService, never()).createStudent(any(StudentRequest.class));
    }

    @Test
    @WithMockUser(username = "user@test.com", roles = {"STUDENT"})
    void getStudentById_ValidRequest_ReturnsStudent() throws Exception {
        when(studentService.getStudentById(1L)).thenReturn(studentResponse);

        mockMvc.perform(get("/api/students/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1L));

        verify(studentService, times(1)).getStudentById(1L);
    }

    @Test
    @WithMockUser(username = "admin@test.com", roles = {"ADMIN"})
    void deleteStudent_ValidId_ReturnsOk() throws Exception {
        doNothing().when(studentService).deleteStudent(1L);

        mockMvc.perform(delete("/api/students/1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Student deleted successfully"));

        verify(studentService, times(1)).deleteStudent(1L);
    }
}
