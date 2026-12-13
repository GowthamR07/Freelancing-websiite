package com.freelancer.platform.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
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
import com.freelancer.platform.model.Project;
import com.freelancer.platform.model.User;
import com.freelancer.platform.service.UserService;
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
class UserControllerTest {

    private static final String USER_JSON = """
            {"id": 1, "name": "Asha", "email": "asha@example.com"}
            """;

    @Mock
    private UserService userService;

    private MockMvc mockMvc;
    private User user;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new UserController(userService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        user = new User();
        user.setId(1L);
        user.setName("Asha");
        user.setEmail("asha@example.com");
        user.setPassword("dummy-password");
        user.setPhone("0000000000");
        // Same circular link that exists after a hire: user -> project -> user
        user.getProjects().add(new Project("Website", "Build it", user, new Freelancer(), BigDecimal.TEN));
    }

    @Test
    void registerReturnsOnlyPublicFields() throws Exception {
        when(userService.registerUser(any(User.class))).thenReturn(user);

        mockMvc.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON).content("""
                        {"name": "Asha", "email": "asha@example.com", "password": "dummy-password", "phone": "0000000000"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(content().json(USER_JSON, JsonCompareMode.STRICT));
    }

    @Test
    void getByIdReturnsOnlyPublicFieldsAfterHire() throws Exception {
        when(userService.getUserById(1L)).thenReturn(Optional.of(user));

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(content().json(USER_JSON, JsonCompareMode.STRICT));
    }

    @Test
    void getAllReturnsOnlyPublicFields() throws Exception {
        when(userService.getAllUsers()).thenReturn(List.of(user));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(content().json("[" + USER_JSON + "]", JsonCompareMode.STRICT));
    }

    @Test
    void getByIdReturns404ForUnknownUser() throws Exception {
        when(userService.getUserById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"));
    }

    /** Regression test: a client-supplied id used to overwrite the existing account with that id. */
    @Test
    void registerIgnoresClientSuppliedId() throws Exception {
        when(userService.registerUser(any(User.class))).thenReturn(user);

        mockMvc.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON).content("""
                        {"id": 1, "name": "Asha", "email": "asha@example.com",
                         "password": "dummy-password", "phone": "0000000000"}
                        """))
                .andExpect(status().isCreated());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userService).registerUser(captor.capture());
        User passedToService = captor.getValue();
        assertThat(passedToService.getId()).isNull();
        assertThat(passedToService.getName()).isEqualTo("Asha");
        assertThat(passedToService.getEmail()).isEqualTo("asha@example.com");
        assertThat(passedToService.getPassword()).isEqualTo("dummy-password");
        assertThat(passedToService.getPhone()).isEqualTo("0000000000");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{}",
            "{'name': ' ', 'email': 'a@example.com', 'password': 'dummy', 'phone': '0'}",
            "{'name': 'Asha', 'email': 'not-an-email', 'password': 'dummy', 'phone': '0'}",
            "{'name': 'Asha', 'email': 'a@example.com', 'password': '', 'phone': '0'}",
            "{'name': 'Asha', 'email': 'a@example.com', 'password': 'dummy'}"
    })
    void registerRejectsInvalidInput(String json) throws Exception {
        expectRejected(json.replace('\'', '"'));
    }

    @Test
    void registerRejectsNameLongerThanColumn() throws Exception {
        expectRejected("""
                {"name": "%s", "email": "a@example.com", "password": "dummy", "phone": "0"}
                """.formatted("x".repeat(256)));
    }

    private void expectRejected(String json) throws Exception {
        mockMvc.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(userService);
    }

    @Test
    void registerReportsEachInvalidField() throws Exception {
        mockMvc.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON).content("""
                        {"name": "", "email": "bad", "password": "dummy", "phone": "0"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Email should be valid; Name is required"))
                .andExpect(jsonPath("$.fieldErrors.length()").value(2))
                .andExpect(jsonPath("$.fieldErrors.name").value("Name is required"))
                .andExpect(jsonPath("$.fieldErrors.email").value("Email should be valid"));
    }

    @Test
    void registerReturns409ForDuplicateEmail() throws Exception {
        when(userService.registerUser(any(User.class))).thenThrow(new DuplicateEmailException());

        mockMvc.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON).content("""
                        {"name": "Asha", "email": "asha@example.com", "password": "dummy", "phone": "0"}
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email already registered"));
    }
}
