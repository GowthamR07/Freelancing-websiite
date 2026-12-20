package com.freelancer.platform.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record RegisterFreelancerRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must be at most 100 characters")
        String name,
        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        @Size(max = 254, message = "Email is too long")
        String email,
        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 72, message = "Password must be 8 to 72 characters")
        String password,
        @NotBlank(message = "Phone is required")
        @Pattern(regexp = "\\+?[0-9][0-9 -]{6,18}", message = "Enter a valid phone number")
        String phone,
        @Size(max = 1000, message = "Bio must be at most 1000 characters")
        String bio,
        @NotNull(message = "Years of experience is required")
        @Min(value = 0, message = "Experience cannot be negative")
        @Max(value = 60, message = "Experience must be 60 years or less")
        Integer yearsOfExperience,
        @DecimalMin(value = "0.01", message = "Hourly rate must be more than 0")
        @Digits(integer = 8, fraction = 2, message = "Hourly rate has too many digits")
        BigDecimal hourlyRate,
        @NotNull(message = "Add at least one skill")
        @Size(min = 1, max = 20, message = "Add between 1 and 20 skills")
        List<@NotNull(message = "Skill is required") @Valid SkillRequest> skills) {

    /** Records print every field by default, which would put the password in logs. */
    @Override
    public String toString() {
        return "RegisterFreelancerRequest[email=" + email + "]";
    }
}
