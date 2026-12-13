package com.freelancer.platform.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Records print all fields by default, so the registration requests must hide the password. */
class RegisterRequestPasswordTest {

    private static final String PASSWORD = "dummy-password";

    @Test
    void userRequestDoesNotPrintPassword() {
        var request = new RegisterUserRequest("Asha", "asha@example.com", PASSWORD, "0000000000");

        assertThat(request.toString()).contains("asha@example.com").doesNotContain(PASSWORD);
    }

    @Test
    void freelancerRequestDoesNotPrintPassword() {
        var request = new RegisterFreelancerRequest(
                "Ravi", "ravi@example.com", PASSWORD, "0000000000", null, 3, null, null, null);

        assertThat(request.toString()).contains("ravi@example.com").doesNotContain(PASSWORD);
    }
}
