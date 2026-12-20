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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProjectServiceTest {

    private static final long CLIENT_ID = 1L;
    private static final long FREELANCER_ACCOUNT_ID = 2L;
    private static final long STRANGER_ID = 3L;
    private static final long PROFILE_ID = 10L;
    private static final long PROJECT_ID = 100L;

    private final ProjectRepository projects = mock(ProjectRepository.class);
    private final AccountRepository accounts = mock(AccountRepository.class);
    private final FreelancerProfileRepository profiles = mock(FreelancerProfileRepository.class);
    private final ProjectService service = new ProjectService(projects, accounts, profiles);

    private Project project;

    @BeforeEach
    void setUp() {
        Account client = account(CLIENT_ID, "Asha", Role.CLIENT);
        FreelancerProfile freelancer = new FreelancerProfile(
                account(FREELANCER_ACCOUNT_ID, "Ravi", Role.FREELANCER), "bio", 3, BigDecimal.TEN);
        ReflectionTestUtils.setField(freelancer, "id", PROFILE_ID);
        project = new Project("Website", "Build it", client, freelancer, BigDecimal.TEN);

        when(accounts.findById(CLIENT_ID)).thenReturn(Optional.of(client));
        when(profiles.findById(PROFILE_ID)).thenReturn(Optional.of(freelancer));
        when(projects.findById(PROJECT_ID)).thenReturn(Optional.of(project));
        when(projects.save(any(Project.class))).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    void hiringCreatesAPendingProject() {
        ProjectResponse response = service.hire(CLIENT_ID, hire(PROFILE_ID));

        assertThat(response.status()).isEqualTo(ProjectStatus.PENDING);
        assertThat(response.client().name()).isEqualTo("Asha");
        assertThat(response.freelancer().name()).isEqualTo("Ravi");
    }

    @Test
    void hiringAnUnknownFreelancerFails() {
        assertThatThrownBy(() -> service.hire(CLIENT_ID, hire(999L))).isInstanceOf(NotFoundException.class);
    }

    @Test
    void aRepeatedPendingRequestIsRejected() {
        when(projects.existsByClientIdAndFreelancerIdAndTitleIgnoreCaseAndStatus(
                CLIENT_ID, PROFILE_ID, "Website", ProjectStatus.PENDING)).thenReturn(true);

        assertThatThrownBy(() -> service.hire(CLIENT_ID, hire(PROFILE_ID))).isInstanceOf(ConflictException.class);
        verify(projects, never()).save(any(Project.class));
    }

    @Test
    void aProjectCanBeAcceptedAndThenCompleted() {
        service.updateStatus(PROJECT_ID, FREELANCER_ACCOUNT_ID, ProjectStatus.IN_PROGRESS);
        assertThat(project.getStartedAt()).isNotNull();

        ProjectResponse done = service.updateStatus(PROJECT_ID, CLIENT_ID, ProjectStatus.COMPLETED);
        assertThat(done.completedAt()).isNotNull();
        assertThat(done.nextStatuses()).isEmpty();
    }

    @Test
    void theClientCannotAcceptOnBehalfOfTheFreelancer() {
        assertThatThrownBy(() -> service.updateStatus(PROJECT_ID, CLIENT_ID, ProjectStatus.IN_PROGRESS))
                .isInstanceOf(ConflictException.class);
        assertThat(project.getStatus()).isEqualTo(ProjectStatus.PENDING);
    }

    @Test
    void outsidersCannotSeeOrChangeAProject() {
        assertThatThrownBy(() -> service.getFor(PROJECT_ID, STRANGER_ID)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> service.updateStatus(PROJECT_ID, STRANGER_ID, ProjectStatus.CANCELLED))
                .isInstanceOf(NotFoundException.class);
    }

    private static HireRequest hire(long freelancerId) {
        return new HireRequest(freelancerId, "Website", "Build it", new BigDecimal("1000"));
    }

    private static Account account(long id, String name, Role role) {
        Account account = new Account(name, name.toLowerCase() + "@example.com", "hash", "9000000000", role);
        ReflectionTestUtils.setField(account, "id", id);
        return account;
    }
}
