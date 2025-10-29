package com.freelancer.platform.repository;

import com.freelancer.platform.model.Freelancer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface FreelancerRepository extends JpaRepository<Freelancer, Long> {
    Optional<Freelancer> findByEmail(String email);
    
    @Query("SELECT DISTINCT f FROM Freelancer f JOIN f.skills fs JOIN fs.skill s WHERE s.name LIKE %:skillName%")
    List<Freelancer> findBySkillName(@Param("skillName") String skillName);
    
    List<Freelancer> findByYearsOfExperienceGreaterThanEqual(Integer yearsOfExperience);
    
    @Query("SELECT DISTINCT f FROM Freelancer f JOIN f.skills fs JOIN fs.skill s WHERE s.name LIKE %:skillName% AND f.yearsOfExperience >= :minExperience")
    List<Freelancer> findBySkillNameAndMinExperience(@Param("skillName") String skillName, @Param("minExperience") Integer minExperience);
}

