
package com.academic.erp.dto;

public record CourseResponse(
        Long id,
        String courseCode,
        String name,
        String description,
        Integer year,
        Integer term,
        String faculty,
        Integer credits,
        Integer capacity,
        boolean active
) {}
