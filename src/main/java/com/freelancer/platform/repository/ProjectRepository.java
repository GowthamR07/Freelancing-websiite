package com.freelancer.platform.repository;

import com.freelancer.platform.model.Project;
import com.freelancer.platform.model.ProjectStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    @EntityGraph(attributePaths = {"client", "freelancer.account"})
    List<Project> findByClientIdOrderByIdDesc(Long clientId);

    @EntityGraph(attributePaths = {"client", "freelancer.account"})
    List<Project> findByFreelancerAccountIdOrderByIdDesc(Long accountId);

    boolean existsByClientIdAndFreelancerIdAndTitleIgnoreCaseAndStatus(
            Long clientId, Long freelancerId, String title, ProjectStatus status);
}
