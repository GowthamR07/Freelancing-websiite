package com.freelancer.platform.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record HireRequest(
        @NotNull(message = "User id is required")
        Long userId,

        @NotNull(message = "Freelancer id is required")
        Long freelancerId,

        @NotBlank(message = "Title is required")
        @Size(max = 255, message = "Title must be at most 255 characters")
        String title,

        String description,

        @NotNull(message = "Budget is required")
        @PositiveOrZero(message = "Budget cannot be negative")
        @Digits(integer = 8, fraction = 2, message = "Budget can have at most 8 digits and 2 decimals")
        BigDecimal budget) {
}
