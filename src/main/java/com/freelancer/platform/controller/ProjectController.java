package com.freelancer.platform.controller;

import com.freelancer.platform.model.Project;
import com.freelancer.platform.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/projects")
@CrossOrigin(origins = "*")
public class ProjectController {
    
    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping("/hire")
    public ResponseEntity<?> hireFreelancer(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.parseLong(request.get("userId").toString());
            Long freelancerId = Long.parseLong(request.get("freelancerId").toString());
            String title = (String) request.get("title");
            String description = (String) request.get("description");
            java.math.BigDecimal budget = new java.math.BigDecimal(request.get("budget").toString());
            
            Project project = projectService.hireFreelancer(userId, freelancerId, title, description, budget);
            return ResponseEntity.status(HttpStatus.CREATED).body(project);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Project> getProjectById(@PathVariable Long id) {
        return projectService.getProjectById(id)
            .map(project -> ResponseEntity.ok(project))
            .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Project>> getProjectsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(projectService.getProjectsByUserId(userId));
    }
    
    @GetMapping("/freelancer/{freelancerId}")
    public ResponseEntity<List<Project>> getProjectsByFreelancer(@PathVariable Long freelancerId) {
        return ResponseEntity.ok(projectService.getProjectsByFreelancerId(freelancerId));
    }
    
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateProjectStatus(@PathVariable Long id, @RequestBody Map<String, String> request) {
        try {
            String status = request.get("status");
            Project project = projectService.updateProjectStatus(id, status);
            return ResponseEntity.ok(project);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    
    @GetMapping
    public ResponseEntity<List<Project>> getAllProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }
}

