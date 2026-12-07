package com.academic.erp.controller;

import com.academic.erp.dto.AssignSpecialisationRequest;
import com.academic.erp.dto.SpecialisationRequest;
import com.academic.erp.entity.Specialisation;
import com.academic.erp.service.SpecialisationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/specialisations")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class SpecialisationController {

    private final SpecialisationService service;

    @PostMapping
    public ResponseEntity<Specialisation> create(
            @Valid @RequestBody SpecialisationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(request));
    }

    @PutMapping("/{id}/courses")
    public ResponseEntity<List<Long>> assignCourses(
            @PathVariable Long id,
            @Valid @RequestBody AssignSpecialisationRequest request) {
        return ResponseEntity.ok(
                service.assignCourses(id, request.courseIds()));
    }

    @GetMapping("/{id}/courses")
    public ResponseEntity<List<Long>> getCourses(@PathVariable Long id) {
        return ResponseEntity.ok(service.getCourses(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteSpecialisation(id);
        return ResponseEntity.noContent().build();
    }
}