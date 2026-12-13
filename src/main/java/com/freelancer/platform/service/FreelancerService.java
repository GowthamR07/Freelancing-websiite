package com.freelancer.platform.service;

import com.freelancer.platform.exception.DuplicateEmailException;
import com.freelancer.platform.model.Freelancer;
import com.freelancer.platform.model.Skill;
import com.freelancer.platform.model.FreelancerSkill;
import com.freelancer.platform.repository.FreelancerRepository;
import com.freelancer.platform.repository.SkillRepository;
import com.freelancer.platform.repository.FreelancerSkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FreelancerService {
    
    private final FreelancerRepository freelancerRepository;
    private final SkillRepository skillRepository;
    private final FreelancerSkillRepository freelancerSkillRepository;

    public FreelancerService(FreelancerRepository freelancerRepository,
                             SkillRepository skillRepository,
                             FreelancerSkillRepository freelancerSkillRepository) {
        this.freelancerRepository = freelancerRepository;
        this.skillRepository = skillRepository;
        this.freelancerSkillRepository = freelancerSkillRepository;
    }

    @Transactional
    public Freelancer registerFreelancer(Freelancer freelancer, List<String> skillNames, List<String> proficiencyLevels) {
        // Check if email already exists
        if (freelancerRepository.findByEmail(freelancer.getEmail()).isPresent()) {
            throw new DuplicateEmailException();
        }
        
        Freelancer savedFreelancer = freelancerRepository.save(freelancer);
        
        // Add skills
        if (skillNames != null && proficiencyLevels != null) {
            for (int i = 0; i < skillNames.size() && i < proficiencyLevels.size(); i++) {
                final int index = i;
                final String skillName = skillNames.get(index);
                final String proficiencyLevel = proficiencyLevels.get(index);
                
                Skill skill = skillRepository.findByName(skillName)
                    .orElseGet(() -> skillRepository.save(new Skill(skillName)));
                
                FreelancerSkill freelancerSkill = new FreelancerSkill();
                freelancerSkill.setFreelancer(savedFreelancer);
                freelancerSkill.setSkill(skill);
                freelancerSkill.setProficiencyLevel(proficiencyLevel);
                freelancerSkillRepository.save(freelancerSkill);
            }
        }
        
        return savedFreelancer;
    }
    
    public Optional<Freelancer> getFreelancerById(Long id) {
        return freelancerRepository.findById(id);
    }
    
    public Optional<Freelancer> getFreelancerByEmail(String email) {
        return freelancerRepository.findByEmail(email);
    }
    
    public List<Freelancer> getAllFreelancers() {
        return freelancerRepository.findAll();
    }
    
    public List<Freelancer> searchFreelancers(String skillName, Integer minExperience) {
        if (skillName != null && !skillName.isEmpty() && minExperience != null) {
            return freelancerRepository.findBySkillNameAndMinExperience(skillName, minExperience);
        } else if (skillName != null && !skillName.isEmpty()) {
            return freelancerRepository.findBySkillName(skillName);
        } else if (minExperience != null) {
            return freelancerRepository.findByYearsOfExperienceGreaterThanEqual(minExperience);
        }
        return getAllFreelancers();
    }
    
    public List<String> getFreelancerSkillNames(Freelancer freelancer) {
        return freelancer.getSkills().stream()
            .map(fs -> fs.getSkill().getName())
            .collect(Collectors.toList());
    }
}


