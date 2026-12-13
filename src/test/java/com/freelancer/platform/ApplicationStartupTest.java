package com.freelancer.platform;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Starts the full application context against a disposable MySQL database.
 * Uses separate DB_TEST_* variables so it can never pick up the real database from .env.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=${DB_TEST_URL}",
        "spring.datasource.username=${DB_TEST_USERNAME}",
        "spring.datasource.password=${DB_TEST_PASSWORD}"
})
@EnabledIfEnvironmentVariable(named = "DB_TEST_URL", matches = ".+")
class ApplicationStartupTest {

    @Autowired
    private DataSource dataSource;

    @Test
    void startsAndConnectsToMySql() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(connection.isValid(5)).isTrue();
            assertThat(connection.getMetaData().getDatabaseProductName()).isEqualTo("MySQL");
        }
    }
}
