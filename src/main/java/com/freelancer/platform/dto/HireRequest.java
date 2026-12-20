package com.freelancer.platform.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** There is no client id here on purpose: the client is always the logged-in account. */
public record HireRequest(
        @NotNull(message = "Freelancer is required")
        Long freelancerId,
        @NotBlank(message = "Title is required")
        @Size(max = 150, message = "Title must be at most 150 characters")
        String title,
        @NotBlank(message = "Description is required")
        @Size(max = 2000, message = "Description must be at most 2000 characters")
        String description,
        @NotNull(message = "Budget is required")
        @DecimalMin(value = "1", message = "Budget must be at least 1")
        @Digits(integer = 8, fraction = 2, message = "Budget has too many digits")
        BigDecimal budget) {
}
