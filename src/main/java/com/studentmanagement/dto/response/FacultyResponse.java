package com.studentmanagement.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FacultyResponse {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String qualification;
    private String departmentCode;
    private String departmentName;
    private LocalDateTime createdDate;
}
