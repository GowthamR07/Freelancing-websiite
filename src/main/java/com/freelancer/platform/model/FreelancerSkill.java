package com.freelancer.platform.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "freelancer_skills")
public class FreelancerSkill {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "freelancer_id", nullable = false)
    @NotNull
    @JsonIgnoreProperties({"skills", "projects"})
    private Freelancer freelancer;
    
    @ManyToOne
    @JoinColumn(name = "skill_id", nullable = false)
    @NotNull
    @JsonIgnoreProperties({"freelancerSkills"})
    private Skill skill;
    
    @Column(name = "proficiency_level")
    private String proficiencyLevel; // Beginner, Intermediate, Advanced, Expert
    
    // Constructors
    public FreelancerSkill() {}
    
    public FreelancerSkill(Freelancer freelancer, Skill skill, String proficiencyLevel) {
        this.freelancer = freelancer;
        this.skill = skill;
        this.proficiencyLevel = proficiencyLevel;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Freelancer getFreelancer() {
        return freelancer;
    }
    
    public void setFreelancer(Freelancer freelancer) {
        this.freelancer = freelancer;
    }
    
    public Skill getSkill() {
        return skill;
    }
    
    public void setSkill(Skill skill) {
        this.skill = skill;
    }
    
    public String getProficiencyLevel() {
        return proficiencyLevel;
    }
    
    public void setProficiencyLevel(String proficiencyLevel) {
        this.proficiencyLevel = proficiencyLevel;
    }
}

