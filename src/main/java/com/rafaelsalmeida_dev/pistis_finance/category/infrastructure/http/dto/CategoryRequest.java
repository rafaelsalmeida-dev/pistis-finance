package com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.http.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must have at most 100 characters")
        String name,

        @Size(max = 255, message = "Description must have at most 255 characters")
        String description

) {
}
