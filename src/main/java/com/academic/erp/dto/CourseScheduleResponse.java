package com.academic.erp.dto;

public record CourseScheduleResponse(
        Long id,
        Long courseId,
        String time,
        String day,
        String room,
        String building
) {
}