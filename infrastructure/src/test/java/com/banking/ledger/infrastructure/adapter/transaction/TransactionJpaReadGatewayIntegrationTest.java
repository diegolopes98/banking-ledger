package com.banking.ledger.infrastructure.adapter.transaction;

import com.banking.ledger.domain.account.AccountId;
import com.banking.ledger.domain.pagination.Direction;
import com.banking.ledger.domain.pagination.Query;
import com.banking.ledger.domain.transaction.TransactionReadGateway;
import com.banking.ledger.domain.transaction.TransactionType;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;

@Transactional
class TransactionJpaReadGatewayIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private TransactionReadGateway transactionReadGateway;

    @Autowired
    private TestDataHelper testDataHelper;

    private UUID accountId;
    private UUID transactionId1;
    private UUID transactionId2;

    @BeforeEach
    void setUp() {
        this.accountId = testDataHelper.setUpAccount(
                "Bob Johnson",
                "MERCHANT",
                "USD",
                100000L
        );

        this.transactionId1 = testDataHelper.setUpTransaction(
                UUID.randomUUID(),
                accountId,
                "CREDIT",
                5000L,
                "payment-ref-001",
                Instant.now(),
                Instant.now()
        );

        this.transactionId2 = testDataHelper.setUpTransaction(
                UUID.randomUUID(),
                accountId,
                "DEBIT",
                2000L,
                "payment-ref-002",
                Instant.now(),
                Instant.now()
        );
    }

    @AfterEach
    void tearDown() {
        testDataHelper.tearDownTransaction(transactionId1);
        testDataHelper.tearDownTransaction(transactionId2);
        testDataHelper.tearDownAccount(accountId);
    }

    @Test
    void findAllByAccountId_shouldReturnTransactions_whenExists() {
        // Given
        final var query = new Query(0, 10, Direction.ASC);

        // When
        final var result = transactionReadGateway.findAllByAccountId(AccountId.from(accountId), query);

        // Then
        assertNotNull(result);
        assertEquals(2, result.total());
        assertEquals(0, result.currentPage());
        assertEquals(10, result.perPage());

        final var transactions = result.items();
        assertEquals(2, transactions.size());

        final var transaction1 = transactions.get(0);
        assertEquals(transactionId1, transaction1.getId().getValue());
        assertEquals(accountId, transaction1.getAccountId().getValue());
        assertEquals(TransactionType.CREDIT, transaction1.getType());
        assertEquals(5000L, transaction1.getAmount());

        final var transaction2 = transactions.get(1);
        assertEquals(transactionId2, transaction2.getId().getValue());
        assertEquals(accountId, transaction2.getAccountId().getValue());
        assertEquals(TransactionType.DEBIT, transaction2.getType());
        assertEquals(2000L, transaction2.getAmount());
    }
}
