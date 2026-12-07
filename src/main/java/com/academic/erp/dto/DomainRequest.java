package com.academic.erp.dto;

import jakarta.validation.constraints.NotBlank;

public record DomainRequest(
        @NotBlank String name,
        String description
) {
}