package com.academic.erp.controller;

import com.academic.erp.dto.CourseScheduleRequest;
import com.academic.erp.dto.CourseScheduleResponse;
import com.academic.erp.service.CourseScheduleService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses/{courseId}/schedules")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class CourseScheduleController {

    private final CourseScheduleService scheduleService;

    @PostMapping
    public ResponseEntity<CourseScheduleResponse> createSchedule(
            @PathVariable Long courseId,
            @Valid @RequestBody CourseScheduleRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(scheduleService.createSchedule(courseId, request));
    }

    @GetMapping
    public ResponseEntity<List<CourseScheduleResponse>> getSchedules(
            @PathVariable Long courseId) {

        return ResponseEntity.ok(
                scheduleService.getSchedules(courseId));
    }

    @PutMapping("/{scheduleId}")
    public ResponseEntity<CourseScheduleResponse> updateSchedule(
            @PathVariable Long courseId,
            @PathVariable Long scheduleId,
            @Valid @RequestBody CourseScheduleRequest request) {

        return ResponseEntity.ok(
                scheduleService.updateSchedule(
                        courseId, scheduleId, request));
    }

    @DeleteMapping("/{scheduleId}")
    public ResponseEntity<Void> deleteSchedule(
            @PathVariable Long courseId,
            @PathVariable Long scheduleId) {

        scheduleService.deleteSchedule(courseId, scheduleId);
        return ResponseEntity.noContent().build();
    }
}