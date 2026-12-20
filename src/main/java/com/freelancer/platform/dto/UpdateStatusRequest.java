package com.freelancer.platform.dto;

import com.freelancer.platform.model.ProjectStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(
        @NotNull(message = "Status is required")
        ProjectStatus status) {
}
