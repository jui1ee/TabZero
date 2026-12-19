package com.tabzero.support;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Base for integration tests. Spins up a real PostgreSQL via Testcontainers and
 * wires it in with {@code @ServiceConnection}. The whole class is disabled when
 * Docker is unavailable (e.g. local WSL without Docker), so these tests run in
 * CI and are skipped elsewhere rather than failing.
 */
@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
public abstract class AbstractPostgresIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        // Deterministic signing secret for tests; never the production default.
        registry.add("tabzero.security.jwt.secret",
                () -> "integration-test-signing-secret-that-is-long-enough-123456");
    }
}
