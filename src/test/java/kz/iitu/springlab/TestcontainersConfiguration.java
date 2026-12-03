package kz.iitu.springlab;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Lab 12: every test that needs a database gets a real PostgreSQL 17 in a container. @ServiceConnection
 * writes spring.datasource.* for it, and Flyway migrates the empty database before the tests run.
 * As a bean, the container is started once per Spring test context and shared by the classes that use it.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgres() {
        return new PostgreSQLContainer("postgres:17-alpine");
    }
}
