package com.freelancer.platform.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "freelancer_profiles")
public class FreelancerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false, unique = true)
    private Account account;

    @Column(length = 1000)
    private String bio;

    @Column(name = "years_of_experience", nullable = false)
    private Integer yearsOfExperience;

    @Column(name = "hourly_rate", precision = 10, scale = 2)
    private BigDecimal hourlyRate;

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FreelancerSkill> skills = new ArrayList<>();

    /** Required by JPA. */
    protected FreelancerProfile() {
    }

    public FreelancerProfile(Account account, String bio, Integer yearsOfExperience, BigDecimal hourlyRate) {
        this.account = account;
        this.bio = bio;
        this.yearsOfExperience = yearsOfExperience;
        this.hourlyRate = hourlyRate;
    }

    /** Sets both sides of the relationship, so the object in memory matches what is saved. */
    public void addSkill(Skill skill, ProficiencyLevel level) {
        skills.add(new FreelancerSkill(this, skill, level));
    }

    public Long getId() {
        return id;
    }

    public Account getAccount() {
        return account;
    }

    public String getBio() {
        return bio;
    }

    public Integer getYearsOfExperience() {
        return yearsOfExperience;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public List<FreelancerSkill> getSkills() {
        return skills;
    }
}
