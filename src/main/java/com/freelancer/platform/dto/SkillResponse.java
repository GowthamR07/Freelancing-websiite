package com.freelancer.platform.dto;

import com.freelancer.platform.model.FreelancerSkill;
import com.freelancer.platform.model.ProficiencyLevel;

public record SkillResponse(
        String name,
        ProficiencyLevel level) {

    public static SkillResponse from(FreelancerSkill link) {
        return new SkillResponse(link.getSkill().getName(), link.getProficiencyLevel());
    }
}
