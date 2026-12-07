package com.academic.erp.controller;

import com.academic.erp.dto.AssignDomainRequest;
import com.academic.erp.dto.DomainRequest;
import com.academic.erp.entity.Domain;
import com.academic.erp.service.DomainService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/domains")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class DomainController {

    private final DomainService domainService;

    @PostMapping
    public ResponseEntity<Domain> create(
            @Valid @RequestBody DomainRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(domainService.create(request));
    }

    @PutMapping("/courses/{courseId}")
    public ResponseEntity<List<Long>> assignDomains(
            @PathVariable Long courseId,
            @Valid @RequestBody AssignDomainRequest request) {

        return ResponseEntity.ok(
                domainService.assignDomains(
                        courseId, request.domainIds()));
    }

    @GetMapping("/courses/{courseId}")
    public ResponseEntity<List<Long>> getDomains(
            @PathVariable Long courseId) {

        return ResponseEntity.ok(
                domainService.getDomains(courseId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        domainService.deleteDomain(id);
        return ResponseEntity.noContent().build();
    }
}