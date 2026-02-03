package com.banking.ledger.infrastructure.adapter.transaction;

import com.banking.ledger.domain.account.AccountId;
import com.banking.ledger.domain.transaction.Transaction;
import com.banking.ledger.domain.transaction.TransactionType;
import com.banking.ledger.domain.transaction.TransactionWriteGateway;
import com.banking.ledger.infrastructure.configuration.AbstractPostgresIntegrationTest;
import com.banking.ledger.infrastructure.configuration.TestDataHelper;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@Transactional
class TransactionJpaWriteGatewayIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private TransactionWriteGateway transactionWriteGateway;

    @Autowired
    private TestDataHelper testDataHelper;

    @Autowired
    private EntityManager entityManager;

    private UUID accountId;
    private UUID transactionId;

    @BeforeEach
    void setUp() {
        this.accountId = testDataHelper.setUpAccount(
                UUID.randomUUID(),
                "Jane Doe",
                "MERCHANT",
                "USD",
                100000L,
                1L,
                Instant.now(),
                Instant.now()
        );
    }

    @AfterEach
    void tearDown() {
        testDataHelper.tearDownTransaction(transactionId);
        testDataHelper.tearDownAccount(accountId);
    }

    @Test
    void create_shouldPersistTransaction_whenValid() {
        // Given
        final var transaction = Transaction.newTransaction(
                AccountId.from(accountId),
                TransactionType.CREDIT,
                5000L,
                Optional.of("payment-ref-123")
        );

        // When
        final var createdTransaction = transactionWriteGateway.create(transaction);
        this.transactionId = createdTransaction.getId().getValue();
        entityManager.flush();

        // Then
        assertNotNull(createdTransaction);
        assertNotNull(createdTransaction.getId());
        assertEquals(accountId, createdTransaction.getAccountId().getValue());
        assertEquals(TransactionType.CREDIT, createdTransaction.getType());
        assertEquals(5000L, createdTransaction.getAmount());
        assertEquals(Optional.of("payment-ref-123"), createdTransaction.getPaymentReference());

        // Verify it exists in database
        final var count = testDataHelper.countTransactionsByAccountId(accountId);
        assertEquals(1, count);
    }
}
