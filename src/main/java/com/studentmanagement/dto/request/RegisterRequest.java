package com.studentmanagement.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters long")
    private String password;

    @NotBlank(message = "Role is required")
    private String role; // ADMIN, FACULTY, STUDENT

    // Fields for Profile (Faculty / Student)
    @NotBlank(message = "Name is required for profiles")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Phone must be a valid number of 10 to 15 digits")
    private String phone;

    // Student specific fields
    private String rollNumber;
    private LocalDate dob;
    private String gender;
    private String address;
    private Integer semester;

    // Faculty specific fields
    private String qualification;

    // Common fields
    private Long departmentId;
}
