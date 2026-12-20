package com.freelancer.platform.dto;

import com.freelancer.platform.model.FreelancerProfile;

import java.math.BigDecimal;
import java.util.List;

/** Public profile. Contact details are left out; they appear only inside a project. */
public record FreelancerResponse(
        Long id,
        String name,
        String bio,
        Integer yearsOfExperience,
        BigDecimal hourlyRate,
        List<SkillResponse> skills) {

    public static FreelancerResponse from(FreelancerProfile profile) {
        return new FreelancerResponse(
                profile.getId(),
                profile.getAccount().getName(),
                profile.getBio(),
                profile.getYearsOfExperience(),
                profile.getHourlyRate(),
                profile.getSkills().stream().map(SkillResponse::from).toList());
    }
}
