
package com.academic.erp.controller;

import com.academic.erp.dto.CourseRequest;
import com.academic.erp.dto.CourseResponse;
import com.academic.erp.service.CourseService;
import com.academic.erp.dto.PrerequisiteRequest;

import jakarta.validation.Valid;
import java.util.List;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;



@RestController
@RequestMapping("/api/courses")
@CrossOrigin(origins = "http://localhost:5173")
public class CourseController {

    private final CourseService courseService;


    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    // CREATE
    @PostMapping
    public ResponseEntity<CourseResponse> createCourse(
            @Valid @RequestBody CourseRequest request) {

        CourseResponse response =
                courseService.createCourse(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // READ ALL
    @GetMapping
    public ResponseEntity<List<CourseResponse>> getAllCourses() {

        return ResponseEntity.ok(
                courseService.getAllCourses()
        );
    }

    // READ ONE
    @GetMapping("/{id}")
    public ResponseEntity<CourseResponse> getCourseById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                courseService.getCourseById(id)
        );
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<CourseResponse> updateCourse(
            @PathVariable Long id,
            @Valid @RequestBody CourseRequest request) {

        return ResponseEntity.ok(
                courseService.updateCourse(id, request)
        );
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(
            @PathVariable Long id) {

        courseService.deleteCourse(id);

        return ResponseEntity.noContent().build();
    }
    @PutMapping("/{courseId}/prerequisites")
    public ResponseEntity<List<Long>> updatePrerequisites(
            @PathVariable Long courseId,
            @Valid @RequestBody PrerequisiteRequest request) {

        return ResponseEntity.ok(
                courseService.updatePrerequisites(courseId, request)
        );
    }

    @GetMapping("/{courseId}/prerequisites")
    public ResponseEntity<List<Long>> getPrerequisites(
            @PathVariable Long courseId) {

        return ResponseEntity.ok(
                courseService.getPrerequisites(courseId)
        );
    }
    @GetMapping("/{courseId}/dependents")
    public ResponseEntity<List<String>> getDependents(@PathVariable Long courseId) {
        return ResponseEntity.ok(courseService.getDependentCourseCodes(courseId));
    }
}
