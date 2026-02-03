package com.banking.ledger.infrastructure.configuration;

import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

public class TestDataHelper {

    private final JdbcTemplate jdbcTemplate;

    public TestDataHelper(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public UUID setUpAccount(
            UUID id,
            String fullName,
            String type,
            String currency,
            Long balance,
            Long version,
            Instant createdAt,
            Instant updatedAt
    ) {
        jdbcTemplate.update(
                """
                INSERT INTO ledger.accounts (id, full_name, type, currency, balance, version, created_at, updated_at)
                VALUES (?, ?, ?::ledger.account_type, ?::ledger.currency, ?, ?, ?, ?)
                """,
                id, fullName, type, currency, balance, version,
                Timestamp.from(createdAt), Timestamp.from(updatedAt)
        );
        return id;
    }

    public UUID setUpAccount(String fullName, String type, String currency, Long balance) {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        return setUpAccount(id, fullName, type, currency, balance, 1L, now, now);
    }

    public UUID setUpTransaction(
            UUID id,
            UUID accountId,
            String type,
            Long amount,
            String paymentReference,
            Instant createdAt,
            Instant updatedAt
    ) {
        jdbcTemplate.update(
                """
                INSERT INTO ledger.transactions (id, account_id, type, amount, payment_reference, created_at, updated_at)
                VALUES (?, ?, ?::ledger.transaction_type, ?, ?, ?, ?)
                """,
                id, accountId, type, amount, paymentReference,
                Timestamp.from(createdAt), Timestamp.from(updatedAt)
        );
        return id;
    }

    public UUID setUpTransaction(UUID accountId, String type, Long amount, String paymentReference) {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        return setUpTransaction(id, accountId, type, amount, paymentReference, now, now);
    }

    public void tearDownAccount(UUID accountId) {
        jdbcTemplate.update("DELETE FROM ledger.transactions WHERE account_id = ?", accountId);
        jdbcTemplate.update("DELETE FROM ledger.accounts WHERE id = ?", accountId);
    }

    public void tearDownTransaction(UUID transactionId) {
        jdbcTemplate.update("DELETE FROM ledger.transactions WHERE id = ?", transactionId);
    }

    public Timestamp getAccountUpdatedAt(UUID accountId) {
        return jdbcTemplate.queryForObject(
                "SELECT updated_at FROM ledger.accounts WHERE id = ?",
                Timestamp.class,
                accountId
        );
    }

    public Integer countTransactionsByAccountId(UUID accountId) {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM ledger.transactions WHERE account_id = ?",
                Integer.class,
                accountId
        );
    }
}
