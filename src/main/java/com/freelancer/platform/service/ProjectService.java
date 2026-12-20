package com.freelancer.platform.service;

import com.freelancer.platform.dto.HireRequest;
import com.freelancer.platform.dto.ProjectResponse;
import com.freelancer.platform.exception.ConflictException;
import com.freelancer.platform.exception.NotFoundException;
import com.freelancer.platform.model.Account;
import com.freelancer.platform.model.FreelancerProfile;
import com.freelancer.platform.model.Project;
import com.freelancer.platform.model.ProjectStatus;
import com.freelancer.platform.model.Role;
import com.freelancer.platform.repository.AccountRepository;
import com.freelancer.platform.repository.FreelancerProfileRepository;
import com.freelancer.platform.repository.ProjectRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectService {

    private static final Logger log = LoggerFactory.getLogger(ProjectService.class);

    private final ProjectRepository projects;
    private final AccountRepository accounts;
    private final FreelancerProfileRepository profiles;

    public ProjectService(ProjectRepository projects, AccountRepository accounts,
                          FreelancerProfileRepository profiles) {
        this.projects = projects;
        this.accounts = accounts;
        this.profiles = profiles;
    }

    @Transactional
    public ProjectResponse hire(Long clientId, HireRequest request) {
        Account client = accounts.findById(clientId)
                .orElseThrow(() -> new NotFoundException("Account not found."));
        FreelancerProfile freelancer = profiles.findById(request.freelancerId())
                .orElseThrow(() -> new NotFoundException("Freelancer not found."));

        String title = request.title().trim();
        if (projects.existsByClientIdAndFreelancerIdAndTitleIgnoreCaseAndStatus(
                clientId, freelancer.getId(), title, ProjectStatus.PENDING)) {
            throw new ConflictException("You already sent this freelancer a pending request with the same title.");
        }
        Project project = projects.save(
                new Project(title, request.description().trim(), client, freelancer, request.budget()));
        log.info("Client {} requested project {}", clientId, project.getId());
        return ProjectResponse.from(project, Role.CLIENT);
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> listFor(Long accountId, Role role) {
        List<Project> found = role == Role.CLIENT
                ? projects.findByClientIdOrderByIdDesc(accountId)
                : projects.findByFreelancerAccountIdOrderByIdDesc(accountId);
        return found.stream().map(project -> ProjectResponse.from(project, role)).toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse getFor(Long projectId, Long accountId) {
        Project project = findProject(projectId);
        return ProjectResponse.from(project, partyRole(project, accountId));
    }

    @Transactional
    public ProjectResponse updateStatus(Long projectId, Long accountId, ProjectStatus next) {
        Project project = findProject(projectId);
        Role actor = partyRole(project, accountId);
        ProjectStatus current = project.getStatus();
        if (!current.canMoveTo(next, actor)) {
            throw new ConflictException("You cannot change this project from " + current + " to " + next + ".");
        }
        project.moveTo(next); // saved by dirty checking when the transaction commits
        log.info("Account {} moved project {} from {} to {}", accountId, projectId, current, next);
        return ProjectResponse.from(project, actor);
    }

    private Project findProject(Long id) {
        return projects.findById(id).orElseThrow(ProjectService::projectNotFound);
    }

    /** Outsiders get the same 404 as a missing project, so ids cannot be probed. */
    private static Role partyRole(Project project, Long accountId) {
        if (project.getClient().getId().equals(accountId)) {
            return Role.CLIENT;
        }
        if (project.getFreelancer().getAccount().getId().equals(accountId)) {
            return Role.FREELANCER;
        }
        throw projectNotFound();
    }

    private static NotFoundException projectNotFound() {
        return new NotFoundException("Project not found.");
    }
}
