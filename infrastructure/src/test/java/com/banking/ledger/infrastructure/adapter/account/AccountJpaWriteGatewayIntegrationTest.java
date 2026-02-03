package com.banking.ledger.infrastructure.adapter.account;

import com.banking.ledger.domain.account.AccountId;
import com.banking.ledger.domain.account.AccountWriteGateway;
import com.banking.ledger.domain.currency.Currency;
import com.banking.ledger.infrastructure.configuration.AbstractPostgresIntegrationTest;
import com.banking.ledger.infrastructure.configuration.TestDataHelper;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Transactional
class AccountJpaWriteGatewayIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private AccountWriteGateway accountWriteGateway;

    @Autowired
    private TestDataHelper testDataHelper;

    private UUID accountId;

    @BeforeEach
    void setUp() {
        this.accountId = testDataHelper.setUpAccount(
                UUID.randomUUID(),
                "John Doe",
                "MERCHANT",
                "USD",
                50000L,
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
        final var result = accountWriteGateway.findById(AccountId.from(accountId));

        // Then
        assertTrue(result.isPresent());
        var account = result.get();
        assertEquals(accountId, account.getId().getValue());
        assertEquals("John Doe", account.getFullName());
        assertEquals(Currency.USD, account.getCurrency());
        assertEquals(50000L, account.getBalance().amount());
        assertEquals(1L, account.getVersion().number());
    }

    @Test
    void findById_shouldReturnEmpty_whenNotExists() {
        // Given
        final var id = UUID.randomUUID();

        // When
        final var result = accountWriteGateway.findById(AccountId.from(id));

        // Then
        assertTrue(result.isEmpty());
    }

    @Test
    void findByNameAndCurrency_shouldReturnAccount_whenExists() {
        // When
        final var result = accountWriteGateway.findByFullNameAndCurrency("John Doe", Currency.USD);

        // Then
        assertTrue(result.isPresent());
        final var account = result.get();
        assertEquals(accountId, account.getId().getValue());
        assertEquals("John Doe", account.getFullName());
        assertEquals(Currency.USD, account.getCurrency());
        assertEquals(50000L, account.getBalance().amount());
        assertEquals(1L, account.getVersion().number());
    }

    @Test
    void findByNameAndCurrency_shouldReturnEmpty_whenNotExists() {
        // When
        final var result = accountWriteGateway.findByFullNameAndCurrency("Jon jones", Currency.USD);

        // Then
        assertTrue(result.isEmpty());
    }

    @Test
    void update_shouldUpdateTimestamp() throws InterruptedException {
        // Given
        final var account = accountWriteGateway.findById(AccountId.from(accountId)).orElseThrow();
        final var accountUpdatedAt = testDataHelper.getAccountUpdatedAt(accountId);

        // Wait to ensure timestamp difference
        Thread.sleep(10);

        // When
        final var updatedAccount = accountWriteGateway.update(account);
        entityManager.flush();
        final var updatedAtAfter = testDataHelper.getAccountUpdatedAt(account.getId().getValue());

        // Then
        assertNotNull(updatedAccount);
        assertTrue(updatedAtAfter.after(accountUpdatedAt));
    }
}
