package com.banking.ledger.infrastructure.configuration;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;

@TestConfiguration
public class TestDataHelperConfiguration {

    @Bean
    public TestDataHelper testDataHelper(JdbcTemplate jdbcTemplate) {
        return new TestDataHelper(jdbcTemplate);
    }
}
