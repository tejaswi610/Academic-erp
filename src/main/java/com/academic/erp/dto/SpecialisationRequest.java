package com.academic.erp.dto;

import jakarta.validation.constraints.NotBlank;

public record SpecialisationRequest(
        @NotBlank String name,
        String description
) {
}