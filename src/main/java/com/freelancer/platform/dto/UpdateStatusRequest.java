package com.freelancer.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateStatusRequest(
        @NotBlank(message = "Status is required")
        @Size(max = 255, message = "Status must be at most 255 characters")
        String status) {
}
