package com.freelancer.platform.service;

import com.freelancer.platform.exception.ResourceNotFoundException;
import com.freelancer.platform.model.Project;
import com.freelancer.platform.model.User;
import com.freelancer.platform.model.Freelancer;
import com.freelancer.platform.repository.ProjectRepository;
import com.freelancer.platform.repository.UserRepository;
import com.freelancer.platform.repository.FreelancerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ProjectService {
    
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final FreelancerRepository freelancerRepository;

    public ProjectService(ProjectRepository projectRepository,
                          UserRepository userRepository,
                          FreelancerRepository freelancerRepository) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.freelancerRepository = freelancerRepository;
    }

    @Transactional
    public Project hireFreelancer(Long userId, Long freelancerId, String title, 
                                  String description, java.math.BigDecimal budget) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        Freelancer freelancer = freelancerRepository.findById(freelancerId)
            .orElseThrow(() -> new ResourceNotFoundException("Freelancer not found"));
        
        Project project = new Project(title, description, user, freelancer, budget);
        project.setStatus("Pending");
        return projectRepository.save(project);
    }
    
    public Optional<Project> getProjectById(Long id) {
        return projectRepository.findById(id);
    }
    
    public List<Project> getProjectsByUserId(Long userId) {
        return projectRepository.findByUserId(userId);
    }
    
    public List<Project> getProjectsByFreelancerId(Long freelancerId) {
        return projectRepository.findByFreelancerId(freelancerId);
    }
    
    @Transactional
    public Project updateProjectStatus(Long projectId, String status) {
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
        
        project.setStatus(status);
        
        if ("In Progress".equals(status) && project.getStartedAt() == null) {
            project.setStartedAt(LocalDateTime.now());
        } else if ("Completed".equals(status)) {
            project.setCompletedAt(LocalDateTime.now());
        }
        
        return projectRepository.save(project);
    }
    
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }
}


