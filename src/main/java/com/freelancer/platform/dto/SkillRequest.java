package com.freelancer.platform.dto;

import com.freelancer.platform.model.ProficiencyLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SkillRequest(
        @NotBlank(message = "Skill name is required")
        @Size(max = 50, message = "Skill name must be at most 50 characters")
        String name,
        @NotNull(message = "Choose a level")
        ProficiencyLevel level) {
}
