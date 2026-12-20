package com.freelancer.platform.dto;

import com.freelancer.platform.model.Account;
import com.freelancer.platform.model.Project;
import com.freelancer.platform.model.ProjectStatus;
import com.freelancer.platform.model.Role;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** A project as seen by one of its two parties. nextStatuses tells the page which buttons to show. */
public record ProjectResponse(
        Long id,
        String title,
        String description,
        BigDecimal budget,
        ProjectStatus status,
        Party client,
        Party freelancer,
        LocalDateTime createdAt,
        LocalDateTime startedAt,
        LocalDateTime completedAt,
        List<ProjectStatus> nextStatuses) {

    public record Party(String name, String email, String phone) {

        static Party from(Account account) {
            return new Party(account.getName(), account.getEmail(), account.getPhone());
        }
    }

    public static ProjectResponse from(Project project, Role viewer) {
        return new ProjectResponse(
                project.getId(),
                project.getTitle(),
                project.getDescription(),
                project.getBudget(),
                project.getStatus(),
                Party.from(project.getClient()),
                Party.from(project.getFreelancer().getAccount()),
                project.getCreatedAt(),
                project.getStartedAt(),
                project.getCompletedAt(),
                project.getStatus().nextFor(viewer));
    }
}
