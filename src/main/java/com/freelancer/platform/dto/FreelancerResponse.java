package com.freelancer.platform.dto;

import com.freelancer.platform.model.Freelancer;
import com.freelancer.platform.model.FreelancerSkill;
import java.math.BigDecimal;
import java.util.List;

/** Public view of a freelancer. Never add the password or phone number here. */
public record FreelancerResponse(
        Long id,
        String name,
        String email,
        String bio,
        Integer yearsOfExperience,
        BigDecimal hourlyRate,
        List<SkillEntry> skills) {

    /** Keeps the skills[].skill.name structure that search.html reads. */
    public record SkillEntry(SkillSummary skill, String proficiencyLevel) {

        static SkillEntry from(FreelancerSkill link) {
            return new SkillEntry(
                    new SkillSummary(link.getSkill().getId(), link.getSkill().getName()),
                    link.getProficiencyLevel());
        }
    }

    public record SkillSummary(Long id, String name) {}

    public static FreelancerResponse from(Freelancer freelancer) {
        return new FreelancerResponse(
                freelancer.getId(),
                freelancer.getName(),
                freelancer.getEmail(),
                freelancer.getBio(),
                freelancer.getYearsOfExperience(),
                freelancer.getHourlyRate(),
                freelancer.getSkills().stream().map(SkillEntry::from).toList());
    }
}
