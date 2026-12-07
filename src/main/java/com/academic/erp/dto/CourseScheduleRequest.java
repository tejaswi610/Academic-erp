package com.academic.erp.dto;

import jakarta.validation.constraints.NotBlank;

public record CourseScheduleRequest(

        @NotBlank
        String time,

        @NotBlank
        String day,

        @NotBlank
        String room,

        @NotBlank
        String building

) {
}