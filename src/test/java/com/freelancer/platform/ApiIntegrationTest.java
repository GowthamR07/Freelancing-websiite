package com.freelancer.platform;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Runs the whole application (security, controllers, services, Flyway, database)
 * against an in-memory database. Each test is rolled back afterwards.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ApiIntegrationTest {

    private static final String PASSWORD = "password1";

    @Autowired
    private MockMvc mvc;

    @Test
    void clientHiresFreelancerWhoAcceptsAndClientCompletes() throws Exception {
        registerFreelancer("ravi@example.com", "Java", 5);
        registerClient("asha@example.com");
        MockHttpSession client = login("asha@example.com");
        MockHttpSession freelancer = login("ravi@example.com");

        int projectId = hire(client, firstFreelancerId());

        // The original project broke here: listing projects recursed forever.
        mvc.perform(get("/api/projects").session(freelancer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].client.email").value("asha@example.com"))
                .andExpect(content().string(not(containsString("password"))));

        changeStatus(freelancer, projectId, "IN_PROGRESS", 200);
        changeStatus(freelancer, projectId, "COMPLETED", 409);
        changeStatus(client, projectId, "COMPLETED", 200);
    }

    @Test
    void searchFiltersBySkillAndExperienceAndHidesPrivateData() throws Exception {
        registerFreelancer("ravi@example.com", "Java", 5);
        registerFreelancer("meena@example.com", "Python", 2);

        mvc.perform(get("/api/freelancers").param("skill", "jav"))
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.items[0].skills[0].name").value("Java"))
                .andExpect(content().string(not(containsString("example.com"))))
                .andExpect(content().string(not(containsString("password"))));
        mvc.perform(get("/api/freelancers").param("minExperience", "2"))
                .andExpect(jsonPath("$.totalItems").value(2));
        mvc.perform(get("/api/freelancers").param("skill", "%"))
                .andExpect(jsonPath("$.totalItems").value(0));
    }

    @Test
    void badInputReturnsReadableJsonErrors() throws Exception {
        mvc.perform(post("/api/users/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"nope\",\"password\":\"short\",\"phone\":\"9000000000\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());

        registerClient("asha@example.com");
        mvc.perform(post("/api/users/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(clientJson("ASHA@example.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Email already registered."));
        mvc.perform(get("/api/freelancers").param("page", "-1")).andExpect(status().isBadRequest());
    }

    @Test
    void accessRulesAreEnforced() throws Exception {
        registerFreelancer("ravi@example.com", "Java", 5);
        registerClient("asha@example.com");
        registerClient("outsider@example.com");
        int freelancerId = firstFreelancerId();
        MockHttpSession client = login("asha@example.com");

        mvc.perform(get("/api/projects")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/users").session(client)).andExpect(status().isNotFound());
        mvc.perform(post("/api/projects/hire").session(client).contentType(MediaType.APPLICATION_JSON)
                .content(hireJson(freelancerId))).andExpect(status().isForbidden()); // no CSRF token
        mvc.perform(post("/api/projects/hire").session(login("ravi@example.com")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(hireJson(freelancerId)))
                .andExpect(status().isForbidden()); // freelancers cannot hire

        int projectId = hire(client, freelancerId);
        mvc.perform(get("/api/projects/" + projectId).session(login("outsider@example.com")))
                .andExpect(status().isNotFound());
    }

    @Test
    void wrongPasswordIsRejectedAndLogoutEndsTheSession() throws Exception {
        registerClient("asha@example.com");
        mvc.perform(post("/api/auth/login").with(csrf()).param("email", "asha@example.com").param("password", "wrong"))
                .andExpect(status().isUnauthorized());

        MockHttpSession session = login("asha@example.com");
        mvc.perform(get("/api/auth/me").session(session)).andExpect(jsonPath("$.role").value("CLIENT"));
        mvc.perform(post("/api/auth/logout").session(session).with(csrf())).andExpect(status().isNoContent());
        mvc.perform(get("/api/auth/me")).andExpect(status().isNoContent());
    }

    private void registerClient(String email) throws Exception {
        mvc.perform(post("/api/users/register").with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(clientJson(email))).andExpect(status().isCreated());
    }

    private void registerFreelancer(String email, String skill, int years) throws Exception {
        String json = """
                {"name":"Freelancer","email":"%s","password":"%s","phone":"9000000001","bio":"Hi",
                 "yearsOfExperience":%d,"hourlyRate":500,"skills":[{"name":"%s","level":"EXPERT"}]}
                """.formatted(email, PASSWORD, years, skill);
        mvc.perform(post("/api/freelancers/register").with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().isCreated());
    }

    private MockHttpSession login(String email) throws Exception {
        return (MockHttpSession) mvc.perform(post("/api/auth/login").with(csrf())
                        .param("email", email).param("password", PASSWORD))
                .andExpect(status().isNoContent())
                .andReturn().getRequest().getSession(false);
    }

    private int firstFreelancerId() throws Exception {
        String body = mvc.perform(get("/api/freelancers")).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.items[0].id");
    }

    private int hire(MockHttpSession session, int freelancerId) throws Exception {
        String body = mvc.perform(post("/api/projects/hire").session(session).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(hireJson(freelancerId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private void changeStatus(MockHttpSession session, int projectId, String next, int expected) throws Exception {
        mvc.perform(put("/api/projects/" + projectId + "/status").session(session).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"" + next + "\"}"))
                .andExpect(status().is(expected));
    }

    private static String clientJson(String email) {
        return """
                {"name":"Asha","email":"%s","password":"%s","phone":"9000000000"}
                """.formatted(email, PASSWORD);
    }

    private static String hireJson(int freelancerId) {
        return """
                {"freelancerId":%d,"title":"Website","description":"Build it","budget":1000}
                """.formatted(freelancerId);
    }
}
