package com.freelancer.platform.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.freelancer.platform.dto.RegisterUserRequest;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import java.sql.SQLException;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@ExtendWith(OutputCaptureExtension.class)
class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new FailingController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void notFoundReturns404InStandardFormat() throws Exception {
        mockMvc.perform(get("/test/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("User not found"))
                .andExpect(jsonPath("$.path").value("/test/not-found"))
                .andExpect(jsonPath("$.fieldErrors").doesNotExist());
    }

    @Test
    void duplicateEmailReturns409() throws Exception {
        mockMvc.perform(get("/test/duplicate-email"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email already registered"));
    }

    @Test
    void uniqueConstraintViolationReturns409WithoutSql() throws Exception {
        mockMvc.perform(get("/test/unique-violation"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("This conflicts with existing data"))
                .andExpect(content().string(not(containsString("insert into"))));
    }

    @Test
    void otherDatabaseRejectionReturns400WithoutSql() throws Exception {
        mockMvc.perform(get("/test/data-too-long"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Some of the submitted data is not valid"))
                .andExpect(content().string(not(containsString("insert into"))));
    }

    @Test
    void entityValidationFailureReturns400() throws Exception {
        mockMvc.perform(get("/test/entity-invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Some of the submitted data is not valid"));
    }

    @Test
    void unexpectedErrorReturns500AndHidesDetailsButLogsThem(CapturedOutput output) throws Exception {
        mockMvc.perform(get("/test/unexpected"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Something went wrong. Please try again later."))
                .andExpect(content().string(not(containsString("internal detail"))));

        assertThat(output).contains("internal detail");
    }

    @Test
    void unreadableBodyReturns400() throws Exception {
        mockMvc.perform(post("/test/register").contentType(MediaType.APPLICATION_JSON).content("{bad"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request body is missing or has an invalid format"));
    }

    /** The pages insert the message as HTML, so it must never repeat what the client sent. */
    @Test
    void wrongParameterTypeReturns400WithoutRepeatingInput() throws Exception {
        mockMvc.perform(get("/test/by-id/script-abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid value in the request"));
    }

    @Test
    void unsupportedMethodKeepsItsStatus() throws Exception {
        mockMvc.perform(delete("/test/not-found"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.message").value("Method Not Allowed"));
    }

    /** Regression test: Spring's default handler logged the rejected value, including long passwords. */
    @Test
    void rejectedPasswordIsNotReturnedOrLogged(CapturedOutput output) throws Exception {
        String password = "dummy-secret" + "x".repeat(255);

        mockMvc.perform(post("/test/register").contentType(MediaType.APPLICATION_JSON).content("""
                        {"name": "Asha", "email": "asha@example.com", "password": "%s", "phone": "0"}
                        """.formatted(password)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.password").value("Password must be at most 255 characters"))
                .andExpect(content().string(not(containsString("dummy-secret"))));

        assertThat(output).doesNotContain("dummy-secret");
    }

    @RestController
    static class FailingController {

        @GetMapping("/test/not-found")
        void notFound() {
            throw new ResourceNotFoundException("User not found");
        }

        @GetMapping("/test/duplicate-email")
        void duplicateEmail() {
            throw new DuplicateEmailException();
        }

        @GetMapping("/test/unique-violation")
        void uniqueViolation() {
            throw new DataIntegrityViolationException("insert into users",
                    new org.hibernate.exception.ConstraintViolationException("duplicate", new SQLException("duplicate"),
                            "insert into users", org.hibernate.exception.ConstraintViolationException.ConstraintKind.UNIQUE,
                            "users.email"));
        }

        @GetMapping("/test/data-too-long")
        void dataTooLong() {
            throw new DataIntegrityViolationException("insert into skills", new SQLException("Data too long"));
        }

        @GetMapping("/test/entity-invalid")
        void entityInvalid() {
            throw new ConstraintViolationException("Validation failed for classes", Set.of());
        }

        @GetMapping("/test/unexpected")
        void unexpected() {
            throw new IllegalStateException("internal detail");
        }

        @GetMapping("/test/by-id/{id}")
        void byId(@PathVariable Long id) {
        }

        @PostMapping("/test/register")
        void register(@Valid @RequestBody RegisterUserRequest request) {
        }
    }
}
