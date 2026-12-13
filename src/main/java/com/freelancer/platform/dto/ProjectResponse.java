package com.freelancer.platform.dto;

import com.freelancer.platform.model.Project;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** View of a project. The user and freelancer are id and name only, so the JSON cannot loop. */
public record ProjectResponse(
        Long id,
        String title,
        String description,
        String status,
        BigDecimal budget,
        LocalDateTime createdAt,
        LocalDateTime startedAt,
        LocalDateTime completedAt,
        PersonSummary user,
        PersonSummary freelancer) {

    public record PersonSummary(Long id, String name) {}

    public static ProjectResponse from(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getTitle(),
                project.getDescription(),
                project.getStatus(),
                project.getBudget(),
                project.getCreatedAt(),
                project.getStartedAt(),
                project.getCompletedAt(),
                new PersonSummary(project.getUser().getId(), project.getUser().getName()),
                new PersonSummary(project.getFreelancer().getId(), project.getFreelancer().getName()));
    }
}
