package com.studentmanagement.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarksRequest {

    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotNull(message = "Course ID is required")
    private Long courseId;

    @NotNull(message = "Internal marks are required")
    @Min(value = 0, message = "Internal marks cannot be less than 0")
    @Max(value = 40, message = "Internal marks cannot exceed 40")
    private Double internalMarks;

    @NotNull(message = "External marks are required")
    @Min(value = 0, message = "External marks cannot be less than 0")
    @Max(value = 60, message = "External marks cannot exceed 60")
    private Double externalMarks;
}
