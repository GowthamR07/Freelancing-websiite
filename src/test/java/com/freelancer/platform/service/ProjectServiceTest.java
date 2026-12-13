package com.freelancer.platform.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.freelancer.platform.exception.ResourceNotFoundException;
import com.freelancer.platform.model.Freelancer;
import com.freelancer.platform.model.Project;
import com.freelancer.platform.model.User;
import com.freelancer.platform.repository.FreelancerRepository;
import com.freelancer.platform.repository.ProjectRepository;
import com.freelancer.platform.repository.UserRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    private static final Long USER_ID = 1L;
    private static final Long FREELANCER_ID = 2L;
    private static final BigDecimal BUDGET = new BigDecimal("1000.00");

    @Mock
    private ProjectRepository projectRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private FreelancerRepository freelancerRepository;

    private ProjectService projectService;

    @BeforeEach
    void setUp() {
        projectService = new ProjectService(projectRepository, userRepository, freelancerRepository);
    }

    @Test
    void hireSavesPendingProjectForUserAndFreelancer() {
        User user = new User();
        Freelancer freelancer = new Freelancer();
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(freelancerRepository.findById(FREELANCER_ID)).thenReturn(Optional.of(freelancer));
        when(projectRepository.save(any(Project.class))).thenAnswer(call -> call.getArgument(0));

        Project project = hire();

        assertThat(project.getStatus()).isEqualTo("Pending");
        assertThat(project.getTitle()).isEqualTo("Website");
        assertThat(project.getBudget()).isEqualByComparingTo(BUDGET);
        assertThat(project.getUser()).isSameAs(user);
        assertThat(project.getFreelancer()).isSameAs(freelancer);
        verify(projectRepository).save(project);
    }

    @Test
    void hireRejectsUnknownUserWithoutSaving() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(this::hire).isInstanceOf(ResourceNotFoundException.class).hasMessage("User not found");

        verify(projectRepository, never()).save(any());
    }

    @Test
    void hireRejectsUnknownFreelancerWithoutSaving() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(new User()));
        when(freelancerRepository.findById(FREELANCER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(this::hire).isInstanceOf(ResourceNotFoundException.class).hasMessage("Freelancer not found");

        verify(projectRepository, never()).save(any());
    }

    private Project hire() {
        return projectService.hireFreelancer(USER_ID, FREELANCER_ID, "Website", "Build a website", BUDGET);
    }
}
