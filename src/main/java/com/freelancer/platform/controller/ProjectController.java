package com.freelancer.platform.controller;

import com.freelancer.platform.dto.HireRequest;
import com.freelancer.platform.dto.ProjectResponse;
import com.freelancer.platform.dto.UpdateStatusRequest;
import com.freelancer.platform.security.AccountPrincipal;
import com.freelancer.platform.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Every method acts as the logged-in account; no endpoint accepts a user id from the caller. */
@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping("/hire")
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse hire(@AuthenticationPrincipal AccountPrincipal user,
                                @Valid @RequestBody HireRequest request) {
        return projectService.hire(user.getId(), request);
    }

    @GetMapping
    public List<ProjectResponse> myProjects(@AuthenticationPrincipal AccountPrincipal user) {
        return projectService.listFor(user.getId(), user.getRole());
    }

    @GetMapping("/{id}")
    public ProjectResponse getById(@AuthenticationPrincipal AccountPrincipal user, @PathVariable Long id) {
        return projectService.getFor(id, user.getId());
    }

    @PutMapping("/{id}/status")
    public ProjectResponse updateStatus(@AuthenticationPrincipal AccountPrincipal user,
                                        @PathVariable Long id,
                                        @Valid @RequestBody UpdateStatusRequest request) {
        return projectService.updateStatus(id, user.getId(), request.status());
    }
}
