package com.academic.erp.dto;

import jakarta.validation.constraints.*;

public record CourseRequest(

        @NotBlank(message = "Course code is required")
        @Size(max = 20, message = "Course code cannot exceed 20 characters")
        String courseCode,

        @NotBlank(message = "Course name is required")
        @Size(max = 150, message = "Course name cannot exceed 150 characters")
        String name,

        @Size(max = 1000, message = "Description is too long")
        String description,

        @NotNull(message = "Year is required")
        @Min(value = 1, message = "Year must be at least 1")
        @Max(value = 6, message = "Year cannot exceed 6")
        Integer year,

        @NotNull(message = "Term is required")
        @Min(value = 1, message = "Term must be at least 1")
        @Max(value = 3, message = "Term cannot exceed 3")
        Integer term,

        @NotBlank(message = "Faculty is required")
        @Size(max = 100, message = "Faculty cannot exceed 100 characters")
        String faculty,

        @NotNull(message = "Credits are required")
        @Min(value = 1, message = "Credits must be at least 1")
        @Max(value = 10, message = "Credits cannot exceed 10")
        Integer credits,

        @NotNull(message = "Capacity is required")
        @Min(value = 1, message = "Capacity must be at least 1")
        Integer capacity

) {
}