package com.freelancer.platform.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.freelancer.platform.exception.DuplicateEmailException;
import com.freelancer.platform.model.Freelancer;
import com.freelancer.platform.model.FreelancerSkill;
import com.freelancer.platform.model.Skill;
import com.freelancer.platform.repository.FreelancerRepository;
import com.freelancer.platform.repository.FreelancerSkillRepository;
import com.freelancer.platform.repository.SkillRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FreelancerServiceTest {

    private static final String EMAIL = "dev@example.com";

    @Mock
    private FreelancerRepository freelancerRepository;
    @Mock
    private SkillRepository skillRepository;
    @Mock
    private FreelancerSkillRepository freelancerSkillRepository;

    private FreelancerService freelancerService;
    private Freelancer freelancer;

    @BeforeEach
    void setUp() {
        freelancerService = new FreelancerService(freelancerRepository, skillRepository, freelancerSkillRepository);
        freelancer = new Freelancer();
        freelancer.setEmail(EMAIL);
    }

    @Test
    void reusesExistingSkill() {
        Skill java = new Skill("Java");
        givenEmailIsFree();
        when(skillRepository.findByName("Java")).thenReturn(Optional.of(java));

        freelancerService.registerFreelancer(freelancer, List.of("Java"), List.of("Expert"));

        verify(skillRepository, never()).save(any());
        FreelancerSkill link = savedLink();
        assertThat(link.getFreelancer()).isSameAs(freelancer);
        assertThat(link.getSkill()).isSameAs(java);
        assertThat(link.getProficiencyLevel()).isEqualTo("Expert");
    }

    @Test
    void createsMissingSkill() {
        givenEmailIsFree();
        when(skillRepository.findByName("Java")).thenReturn(Optional.empty());
        when(skillRepository.save(any(Skill.class))).thenAnswer(call -> call.getArgument(0));

        freelancerService.registerFreelancer(freelancer, List.of("Java"), List.of("Expert"));

        verify(skillRepository).save(any(Skill.class));
        assertThat(savedLink().getSkill().getName()).isEqualTo("Java");
    }

    @Test
    void rejectsDuplicateEmailWithoutSaving() {
        when(freelancerRepository.findByEmail(EMAIL)).thenReturn(Optional.of(new Freelancer()));

        assertThatThrownBy(() -> freelancerService.registerFreelancer(freelancer, List.of("Java"), List.of("Expert")))
                .isInstanceOf(DuplicateEmailException.class)
                .hasMessage("Email already registered");

        verify(freelancerRepository, never()).save(any());
        verifyNoInteractions(skillRepository, freelancerSkillRepository);
    }

    private void givenEmailIsFree() {
        when(freelancerRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(freelancerRepository.save(freelancer)).thenReturn(freelancer);
    }

    private FreelancerSkill savedLink() {
        ArgumentCaptor<FreelancerSkill> captor = ArgumentCaptor.forClass(FreelancerSkill.class);
        verify(freelancerSkillRepository).save(captor.capture());
        return captor.getValue();
    }
}
