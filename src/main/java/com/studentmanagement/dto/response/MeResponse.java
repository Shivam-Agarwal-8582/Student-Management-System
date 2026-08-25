package com.studentmanagement.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MeResponse {
    private Long userId;
    private String email;
    private String role;
    private String name;
    private Long studentId;
    private Long facultyId;
    private String departmentCode;
}
