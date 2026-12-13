package com.freelancer.platform.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.freelancer.platform.exception.DuplicateEmailException;
import com.freelancer.platform.exception.GlobalExceptionHandler;
import com.freelancer.platform.model.Freelancer;
import com.freelancer.platform.model.FreelancerSkill;
import com.freelancer.platform.model.Project;
import com.freelancer.platform.model.Skill;
import com.freelancer.platform.model.User;
import com.freelancer.platform.service.FreelancerService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** Strict JSON comparison: any extra field, such as a password, fails the test. */
@ExtendWith(MockitoExtension.class)
class FreelancerControllerTest {

    /** search.html reads skills as freelancer.skills[].skill.name, so that nesting must stay. */
    private static final String FREELANCER_JSON = """
            {"id": 2, "name": "Ravi", "email": "ravi@example.com", "bio": "Java developer",
             "yearsOfExperience": 3, "hourlyRate": 500.50,
             "skills": [{"skill": {"id": 7, "name": "Java"}, "proficiencyLevel": "Expert"}]}
            """;

    @Mock
    private FreelancerService freelancerService;

    private MockMvc mockMvc;
    private Freelancer freelancer;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new FreelancerController(freelancerService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        freelancer = new Freelancer();
        freelancer.setId(2L);
        freelancer.setName("Ravi");
        freelancer.setEmail("ravi@example.com");
        freelancer.setPassword("dummy-password");
        freelancer.setPhone("0000000000");
        freelancer.setBio("Java developer");
        freelancer.setYearsOfExperience(3);
        freelancer.setHourlyRate(new BigDecimal("500.50"));

        Skill java = new Skill("Java");
        java.setId(7L);
        FreelancerSkill link = new FreelancerSkill();
        link.setId(20L);
        link.setFreelancer(freelancer);
        link.setSkill(java);
        link.setProficiencyLevel("Expert");
        freelancer.getSkills().add(link);
        freelancer.getProjects().add(new Project("Website", "Build it", new User(), freelancer, BigDecimal.TEN));
    }

    @Test
    void registerReturnsOnlyPublicFields() throws Exception {
        when(freelancerService.registerFreelancer(any(Freelancer.class), any(), any())).thenReturn(freelancer);

        mockMvc.perform(post("/api/freelancers/register").contentType(MediaType.APPLICATION_JSON).content("""
                        {"name": "Ravi", "email": "ravi@example.com", "password": "dummy-password",
                         "phone": "0000000000", "yearsOfExperience": 3}
                        """))
                .andExpect(status().isCreated())
                .andExpect(content().json(FREELANCER_JSON, JsonCompareMode.STRICT));
    }

    @Test
    void getByIdReturnsOnlyPublicFields() throws Exception {
        when(freelancerService.getFreelancerById(2L)).thenReturn(Optional.of(freelancer));

        mockMvc.perform(get("/api/freelancers/2"))
                .andExpect(status().isOk())
                .andExpect(content().json(FREELANCER_JSON, JsonCompareMode.STRICT));
    }

    @Test
    void searchReturnsOnlyPublicFields() throws Exception {
        when(freelancerService.searchFreelancers("Java", 2)).thenReturn(List.of(freelancer));

        mockMvc.perform(get("/api/freelancers").param("skill", "Java").param("minExperience", "2"))
                .andExpect(status().isOk())
                .andExpect(content().json("[" + FREELANCER_JSON + "]", JsonCompareMode.STRICT));
    }

    @Test
    void getAllReturnsOnlyPublicFields() throws Exception {
        when(freelancerService.getAllFreelancers()).thenReturn(List.of(freelancer));

        mockMvc.perform(get("/api/freelancers/all"))
                .andExpect(status().isOk())
                .andExpect(content().json("[" + FREELANCER_JSON + "]", JsonCompareMode.STRICT));
    }

    /** freelancer-register.html sends hourlyRate as a string, so that must keep working. */
    @Test
    void registerPassesAllFieldsToService() throws Exception {
        when(freelancerService.registerFreelancer(any(Freelancer.class), any(), any())).thenReturn(freelancer);

        mockMvc.perform(post("/api/freelancers/register").contentType(MediaType.APPLICATION_JSON).content("""
                        {"id": 2, "name": "Ravi", "email": "ravi@example.com", "password": "dummy-password",
                         "phone": "0000000000", "bio": "Java developer", "yearsOfExperience": 3,
                         "hourlyRate": "500.50", "skillNames": ["Java"], "proficiencyLevels": ["Expert"]}
                        """))
                .andExpect(status().isCreated());

        ArgumentCaptor<Freelancer> captor = ArgumentCaptor.forClass(Freelancer.class);
        verify(freelancerService).registerFreelancer(captor.capture(), eq(List.of("Java")), eq(List.of("Expert")));
        Freelancer passedToService = captor.getValue();
        assertThat(passedToService.getId()).isNull();
        assertThat(passedToService.getName()).isEqualTo("Ravi");
        assertThat(passedToService.getEmail()).isEqualTo("ravi@example.com");
        assertThat(passedToService.getPassword()).isEqualTo("dummy-password");
        assertThat(passedToService.getPhone()).isEqualTo("0000000000");
        assertThat(passedToService.getBio()).isEqualTo("Java developer");
        assertThat(passedToService.getYearsOfExperience()).isEqualTo(3);
        assertThat(passedToService.getHourlyRate()).isEqualByComparingTo("500.50");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{}",
            "{'name': 'Ravi', 'email': 'r@example.com', 'password': 'dummy', 'phone': '0'}",
            "{'name': 'Ravi', 'email': 'r@example.com', 'password': 'dummy', 'phone': '0', 'yearsOfExperience': -1}",
            "{'name': 'Ravi', 'email': 'bad', 'password': 'dummy', 'phone': '0', 'yearsOfExperience': 1}",
            "{'name': 'Ravi', 'email': 'r@example.com', 'password': 'dummy', 'phone': '0', 'yearsOfExperience': 1, 'hourlyRate': -1}",
            "{'name': 'Ravi', 'email': 'r@example.com', 'password': 'dummy', 'phone': '0', 'yearsOfExperience': 1, 'hourlyRate': 123456789}"
    })
    void registerRejectsInvalidInput(String json) throws Exception {
        mockMvc.perform(post("/api/freelancers/register").contentType(MediaType.APPLICATION_JSON)
                        .content(json.replace('\'', '"')))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(freelancerService);
    }

    @Test
    void registerReturns409ForDuplicateEmail() throws Exception {
        when(freelancerService.registerFreelancer(any(Freelancer.class), any(), any()))
                .thenThrow(new DuplicateEmailException());

        mockMvc.perform(post("/api/freelancers/register").contentType(MediaType.APPLICATION_JSON).content("""
                        {"name": "Ravi", "email": "ravi@example.com", "password": "dummy",
                         "phone": "0", "yearsOfExperience": 3}
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email already registered"));
    }

    @Test
    void getByIdReturns404ForUnknownFreelancer() throws Exception {
        when(freelancerService.getFreelancerById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/freelancers/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Freelancer not found"));
    }
}
