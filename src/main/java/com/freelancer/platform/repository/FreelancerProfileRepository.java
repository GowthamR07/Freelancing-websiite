package com.freelancer.platform.repository;

import com.freelancer.platform.model.FreelancerProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FreelancerProfileRepository extends JpaRepository<FreelancerProfile, Long> {

    /**
     * Pass an empty skill to skip the skill filter. LOCATE treats % and _ as plain text,
     * and EXISTS avoids duplicate rows when several skills match.
     */
    @EntityGraph(attributePaths = "account")
    @Query("""
            SELECT p FROM FreelancerProfile p
            WHERE p.yearsOfExperience >= :minExperience
              AND (:skill = '' OR EXISTS (
                    SELECT fs.id FROM FreelancerSkill fs
                    WHERE fs.profile = p AND LOCATE(:skill, LOWER(fs.skill.name)) > 0))
            """)
    Page<FreelancerProfile> search(@Param("skill") String skill,
                                   @Param("minExperience") int minExperience,
                                   Pageable pageable);
}
