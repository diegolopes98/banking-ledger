package com.banking.ledger.infrastructure.adapter.account;

import com.banking.ledger.domain.account.AccountId;
import com.banking.ledger.domain.account.AccountReadGateway;
import com.banking.ledger.domain.currency.Currency;
import com.banking.ledger.infrastructure.configuration.AbstractPostgresIntegrationTest;
import com.banking.ledger.infrastructure.configuration.TestDataHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Transactional
class AccountReadJpaGatewayIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private AccountReadGateway accountReadGateway;

    @Autowired
    private TestDataHelper testDataHelper;

    private UUID accountId;

    @BeforeEach
    void setUp() {
        this.accountId = testDataHelper.setUpAccount(
                UUID.randomUUID(),
                "Alice Smith",
                "MERCHANT",
                "EUR",
                75000L,
                1L,
                Instant.now(),
                Instant.now()
        );
    }

    @AfterEach
    void tearDown() {
        testDataHelper.tearDownAccount(accountId);
    }

    @Test
    void findById_shouldReturnAccount_whenExists() {
        // When
        final var result = accountReadGateway.findById(AccountId.from(accountId));

        // Then
        assertTrue(result.isPresent());
        final var account = result.get();
        assertEquals(accountId, account.getId().getValue());
        assertEquals("Alice Smith", account.getFullName());
        assertEquals(Currency.EUR, account.getCurrency());
        assertEquals(75000L, account.getBalance().amount());
        assertEquals(1L, account.getVersion().number());
    }
}
