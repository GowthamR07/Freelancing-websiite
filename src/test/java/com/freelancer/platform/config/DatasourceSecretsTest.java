package com.freelancer.platform.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Guards against committing database credentials. Reads the raw file rather than
 * starting Spring, because Spring would replace the placeholders with real values.
 */
class DatasourceSecretsTest {

    /** Matches ${NAME} but not ${NAME:default}, since a default could itself be a secret. */
    private static final String PLACEHOLDER_WITHOUT_DEFAULT = "\\$\\{[A-Z][A-Z0-9_]*}";

    @ParameterizedTest
    @ValueSource(strings = {"spring.datasource.username", "spring.datasource.password"})
    void credentialIsAnEnvironmentPlaceholder(String key) throws IOException {
        String value = loadApplicationProperties().getProperty(key);

        // Compare to a boolean so a failure never prints a leaked secret in the build log.
        assertThat(value != null && value.matches(PLACEHOLDER_WITHOUT_DEFAULT))
                .as("%s must be a ${VARIABLE} placeholder with no default", key)
                .isTrue();
    }

    private static Properties loadApplicationProperties() throws IOException {
        try (InputStream in = DatasourceSecretsTest.class.getResourceAsStream("/application.properties")) {
            assertThat(in).as("application.properties on the classpath").isNotNull();
            Properties properties = new Properties();
            properties.load(in);
            return properties;
        }
    }
}
