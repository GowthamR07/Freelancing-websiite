package com.freelancer.platform.dto;

import com.freelancer.platform.model.Freelancer;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

/** Fields a client may send when registering as a freelancer. */
public record RegisterFreelancerRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 255, message = "Name must be at most 255 characters")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Email should be valid")
        @Size(max = 255, message = "Email must be at most 255 characters")
        String email,

        @NotBlank(message = "Password is required")
        @Size(max = 255, message = "Password must be at most 255 characters")
        String password,

        @NotBlank(message = "Phone is required")
        @Size(max = 255, message = "Phone must be at most 255 characters")
        String phone,

        String bio,

        @NotNull(message = "Years of experience is required")
        @PositiveOrZero(message = "Years of experience cannot be negative")
        Integer yearsOfExperience,

        @PositiveOrZero(message = "Hourly rate cannot be negative")
        @Digits(integer = 8, fraction = 2, message = "Hourly rate can have at most 8 digits and 2 decimals")
        BigDecimal hourlyRate,

        List<String> skillNames,

        List<String> proficiencyLevels) {

    /** Skills are not set here: the service looks them up or creates them. */
    public Freelancer toEntity() {
        Freelancer freelancer = new Freelancer();
        freelancer.setName(name);
        freelancer.setEmail(email);
        freelancer.setPassword(password);
        freelancer.setPhone(phone);
        freelancer.setBio(bio);
        freelancer.setYearsOfExperience(yearsOfExperience);
        freelancer.setHourlyRate(hourlyRate);
        return freelancer;
    }

    /** A record prints every field by default, which could put the password in a log. */
    @Override
    public String toString() {
        return "RegisterFreelancerRequest[name=" + name + ", email=" + email + ", password=***]";
    }
}
