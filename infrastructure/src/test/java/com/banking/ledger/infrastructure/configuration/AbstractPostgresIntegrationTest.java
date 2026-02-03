package com.banking.ledger.infrastructure.configuration;

import org.flywaydb.core.Flyway;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@SpringBootTest
@ActiveProfiles("test-integration")
@Import(TestDataHelperConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
public abstract class AbstractPostgresIntegrationTest {

    private static final PostgreSQLContainer<?> postgres;

    static {
        postgres = new PostgreSQLContainer<>(DockerImageName.parse("postgres:18.1-alpine"))
                .withDatabaseName("testdb")
                .withUsername("test")
                .withPassword("test");

        postgres.start();

        Flyway flyway = Flyway.configure()
                .dataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword())
                .locations("classpath:db/migration")
                .load();
        flyway.migrate();
    }

    @DynamicPropertySource
    static void registerPostgresProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.reader.jdbc-url", postgres::getJdbcUrl);
        registry.add("spring.datasource.reader.username", postgres::getUsername);
        registry.add("spring.datasource.reader.password", postgres::getPassword);
        registry.add("spring.datasource.writer.jdbc-url", postgres::getJdbcUrl);
        registry.add("spring.datasource.writer.username", postgres::getUsername);
        registry.add("spring.datasource.writer.password", postgres::getPassword);
        registry.add("spring.flyway.enabled", () -> "false");
    }
}
