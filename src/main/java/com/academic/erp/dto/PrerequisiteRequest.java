package com.academic.erp.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public record PrerequisiteRequest(
        @NotNull
        List<Long> prerequisiteIds
) {
}