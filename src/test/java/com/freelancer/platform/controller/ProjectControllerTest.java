package com.freelancer.platform.controller;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.freelancer.platform.exception.GlobalExceptionHandler;
import com.freelancer.platform.exception.ResourceNotFoundException;
import com.freelancer.platform.model.Freelancer;
import com.freelancer.platform.model.Project;
import com.freelancer.platform.model.User;
import com.freelancer.platform.service.ProjectService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** Strict JSON comparison: any extra field, such as a password, fails the test. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT) // the list test stubs three endpoints and calls one per run
class ProjectControllerTest {

    private static final String PROJECT_JSON = """
            {"id": 3, "title": "Website", "description": "Build it", "status": "Pending", "budget": 1000.25,
             "createdAt": "2026-01-02T10:30:00", "startedAt": null, "completedAt": null,
             "user": {"id": 1, "name": "Asha"}, "freelancer": {"id": 2, "name": "Ravi"}}
            """;

    @Mock
    private ProjectService projectService;

    private MockMvc mockMvc;
    private Project project;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ProjectController(projectService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        User user = new User();
        user.setId(1L);
        user.setName("Asha");
        user.setPassword("dummy-password");
        Freelancer freelancer = new Freelancer();
        freelancer.setId(2L);
        freelancer.setName("Ravi");
        freelancer.setPassword("dummy-password");
        project = new Project("Website", "Build it", user, freelancer, new BigDecimal("1000.25"));
        project.setId(3L);
        project.setCreatedAt(LocalDateTime.of(2026, 1, 2, 10, 30));
        // Same circular links that exist after a hire
        user.getProjects().add(project);
        freelancer.getProjects().add(project);
    }

    @Test
    void hireReturnsProjectWithoutLoopingOrLeaking() throws Exception {
        when(projectService.hireFreelancer(1L, 2L, "Website", "Build it", new BigDecimal("1000.25")))
                .thenReturn(project);

        mockMvc.perform(post("/api/projects/hire").contentType(MediaType.APPLICATION_JSON).content("""
                        {"userId": 1, "freelancerId": 2, "title": "Website", "description": "Build it", "budget": 1000.25}
                        """))
                .andExpect(status().isCreated())
                .andExpect(content().json(PROJECT_JSON, JsonCompareMode.STRICT));
    }

    @Test
    void getByIdReturnsProjectWithoutLoopingOrLeaking() throws Exception {
        when(projectService.getProjectById(3L)).thenReturn(Optional.of(project));

        mockMvc.perform(get("/api/projects/3"))
                .andExpect(status().isOk())
                .andExpect(content().json(PROJECT_JSON, JsonCompareMode.STRICT));
    }

    @Test
    void updateStatusReturnsProjectWithoutLoopingOrLeaking() throws Exception {
        when(projectService.updateProjectStatus(3L, "Pending")).thenReturn(project);

        mockMvc.perform(put("/api/projects/3/status").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"Pending\"}"))
                .andExpect(status().isOk())
                .andExpect(content().json(PROJECT_JSON, JsonCompareMode.STRICT));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/projects", "/api/projects/user/1", "/api/projects/freelancer/2"})
    void listsReturnProjectsWithoutLoopingOrLeaking(String url) throws Exception {
        when(projectService.getAllProjects()).thenReturn(List.of(project));
        when(projectService.getProjectsByUserId(1L)).thenReturn(List.of(project));
        when(projectService.getProjectsByFreelancerId(2L)).thenReturn(List.of(project));

        mockMvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(content().json("[" + PROJECT_JSON + "]", JsonCompareMode.STRICT));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{}",
            "{'freelancerId': 2, 'title': 'Website', 'budget': 10}",
            "{'userId': 1, 'title': 'Website', 'budget': 10}",
            "{'userId': 1, 'freelancerId': 2, 'title': ' ', 'budget': 10}",
            "{'userId': 1, 'freelancerId': 2, 'title': 'Website'}",
            "{'userId': 1, 'freelancerId': 2, 'title': 'Website', 'budget': -1}"
    })
    void hireRejectsInvalidInput(String json) throws Exception {
        mockMvc.perform(post("/api/projects/hire").contentType(MediaType.APPLICATION_JSON)
                        .content(json.replace('\'', '"')))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(projectService);
    }

    @Test
    void updateStatusRejectsMissingStatus() throws Exception {
        mockMvc.perform(put("/api/projects/3/status").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(projectService);
    }

    @Test
    void hireReturns404ForUnknownUser() throws Exception {
        when(projectService.hireFreelancer(99L, 2L, "Website", null, BigDecimal.TEN))
                .thenThrow(new ResourceNotFoundException("User not found"));

        mockMvc.perform(post("/api/projects/hire").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"userId": 99, "freelancerId": 2, "title": "Website", "budget": 10}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"));
    }

    @Test
    void getByIdReturns404ForUnknownProject() throws Exception {
        when(projectService.getProjectById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/projects/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Project not found"));
    }

    @Test
    void updateStatusReturns404ForUnknownProject() throws Exception {
        when(projectService.updateProjectStatus(99L, "Completed"))
                .thenThrow(new ResourceNotFoundException("Project not found"));

        mockMvc.perform(put("/api/projects/99/status").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"Completed\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Project not found"));
    }
}
