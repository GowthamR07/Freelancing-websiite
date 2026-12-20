package com.freelancer.platform.service;

import com.freelancer.platform.dto.AccountResponse;
import com.freelancer.platform.dto.RegisterClientRequest;
import com.freelancer.platform.dto.RegisterFreelancerRequest;
import com.freelancer.platform.dto.SkillRequest;
import com.freelancer.platform.exception.ConflictException;
import com.freelancer.platform.exception.InvalidRequestException;
import com.freelancer.platform.model.Account;
import com.freelancer.platform.model.FreelancerProfile;
import com.freelancer.platform.model.ProficiencyLevel;
import com.freelancer.platform.model.Role;
import com.freelancer.platform.model.Skill;
import com.freelancer.platform.repository.AccountRepository;
import com.freelancer.platform.repository.FreelancerProfileRepository;
import com.freelancer.platform.repository.SkillRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AccountServiceTest {

    private final AccountRepository accounts = mock(AccountRepository.class);
    private final FreelancerProfileRepository profiles = mock(FreelancerProfileRepository.class);
    private final SkillRepository skills = mock(SkillRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final AccountService service = new AccountService(accounts, profiles, skills, encoder);

    @BeforeEach
    void saveReturnsItsArgument() {
        when(accounts.save(any(Account.class))).thenAnswer(call -> call.getArgument(0));
        when(skills.save(any(Skill.class))).thenAnswer(call -> call.getArgument(0));
        when(encoder.encode("password1")).thenReturn("hashed");
    }

    @Test
    void storesTheHashAndANormalisedEmail() {
        AccountResponse response = service.registerClient(
                new RegisterClientRequest("Asha", " Asha@Example.COM ", "password1", "9000000000"));

        ArgumentCaptor<Account> saved = ArgumentCaptor.forClass(Account.class);
        verify(accounts).save(saved.capture());
        assertThat(saved.getValue().getPasswordHash()).isEqualTo("hashed");
        assertThat(saved.getValue().getEmail()).isEqualTo("asha@example.com");
        assertThat(response.role()).isEqualTo(Role.CLIENT);
    }

    @Test
    void rejectsAnEmailThatIsAlreadyRegistered() {
        when(accounts.existsByEmail("asha@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.registerClient(
                new RegisterClientRequest("Asha", "asha@example.com", "password1", "9000000000")))
                .isInstanceOf(ConflictException.class);
        verify(accounts, never()).save(any(Account.class));
    }

    @Test
    void rejectsAPasswordThatBcryptCannotHold() {
        String thirtyTamilLetters = "அ".repeat(30); // 30 characters but 90 bytes

        assertThatThrownBy(() -> service.registerClient(
                new RegisterClientRequest("Asha", "asha@example.com", thirtyTamilLetters, "9000000000")))
                .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void reusesAnExistingSkillAndKeepsEveryLevel() {
        Skill java = new Skill("Java");
        when(skills.findByNameIgnoreCase("java")).thenReturn(Optional.of(java));
        when(skills.findByNameIgnoreCase("Go")).thenReturn(Optional.empty());

        service.registerFreelancer(freelancer(List.of(
                new SkillRequest("java", ProficiencyLevel.EXPERT),
                new SkillRequest("Go", ProficiencyLevel.BEGINNER))));

        ArgumentCaptor<FreelancerProfile> saved = ArgumentCaptor.forClass(FreelancerProfile.class);
        verify(profiles).save(saved.capture());
        assertThat(saved.getValue().getSkills()).hasSize(2);
        assertThat(saved.getValue().getSkills().get(0).getSkill()).isSameAs(java);
        assertThat(saved.getValue().getSkills().get(1).getProficiencyLevel()).isEqualTo(ProficiencyLevel.BEGINNER);
    }

    @Test
    void rejectsTheSameSkillTwice() {
        when(skills.findByNameIgnoreCase(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.registerFreelancer(freelancer(List.of(
                new SkillRequest("Java", ProficiencyLevel.EXPERT),
                new SkillRequest(" JAVA ", ProficiencyLevel.BEGINNER)))))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("JAVA");
        verify(profiles, never()).save(any(FreelancerProfile.class));
    }

    private static RegisterFreelancerRequest freelancer(List<SkillRequest> skills) {
        return new RegisterFreelancerRequest("Ravi", "ravi@example.com", "password1", "9000000001",
                "Backend developer", 3, new BigDecimal("500"), skills);
    }
}
