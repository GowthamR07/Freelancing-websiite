package com.freelancer.platform.controller;

import com.freelancer.platform.dto.HireRequest;
import com.freelancer.platform.dto.ProjectResponse;
import com.freelancer.platform.dto.UpdateStatusRequest;
import com.freelancer.platform.model.Project;
import com.freelancer.platform.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/projects")
@CrossOrigin(origins = "*")
public class ProjectController {
    
    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping("/hire")
    public ResponseEntity<?> hireFreelancer(@Valid @RequestBody HireRequest request) {
        try {
            Project project = projectService.hireFreelancer(request.userId(), request.freelancerId(),
                request.title(), request.description(), request.budget());
            return ResponseEntity.status(HttpStatus.CREATED).body(ProjectResponse.from(project));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable Long id) {
        return projectService.getProjectById(id)
            .map(project -> ResponseEntity.ok(ProjectResponse.from(project)))
            .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ProjectResponse>> getProjectsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(toResponses(projectService.getProjectsByUserId(userId)));
    }
    
    @GetMapping("/freelancer/{freelancerId}")
    public ResponseEntity<List<ProjectResponse>> getProjectsByFreelancer(@PathVariable Long freelancerId) {
        return ResponseEntity.ok(toResponses(projectService.getProjectsByFreelancerId(freelancerId)));
    }
    
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateProjectStatus(@PathVariable Long id,
                                                 @Valid @RequestBody UpdateStatusRequest request) {
        try {
            Project project = projectService.updateProjectStatus(id, request.status());
            return ResponseEntity.ok(ProjectResponse.from(project));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    
    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getAllProjects() {
        return ResponseEntity.ok(toResponses(projectService.getAllProjects()));
    }

    private static List<ProjectResponse> toResponses(List<Project> projects) {
        return projects.stream().map(ProjectResponse::from).toList();
    }
}
