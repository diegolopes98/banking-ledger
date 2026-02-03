package com.banking.ledger.infrastructure.adapter.transaction.persistence;

import com.banking.ledger.domain.account.AccountId;
import com.banking.ledger.domain.transaction.Transaction;
import com.banking.ledger.domain.transaction.TransactionId;
import com.banking.ledger.domain.transaction.TransactionType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Entity(name = "Transaction")
@Table(name = "transactions", schema = "ledger")
public class TransactionJpaEntity {

    @Id
    private UUID id;

    @Column(name = "account_id", updatable = false, nullable = false)
    private UUID accountId;

    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "type", nullable = false, columnDefinition = "ledger.transaction_type")
    private TransactionType type;

    @Column(name = "amount", nullable = false)
    private Long amount;

    @Column(name = "payment_reference", nullable = true)
    private String paymentReference;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public TransactionJpaEntity() {}

    private TransactionJpaEntity(
            final UUID id,
            final UUID accountId,
            final TransactionType type,
            final Long amount,
            final String paymentReference
    ) {
        this.id = id;
        this.accountId = accountId;
        this.type = type;
        this.amount = amount;
        this.paymentReference = paymentReference;
    }

    public static TransactionJpaEntity from(final Transaction transaction) {
        return new TransactionJpaEntity(
                transaction.getId().getValue(),
                transaction.getAccountId().getValue(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getPaymentReference().orElse(null)
        );
    }

    public Transaction toDomain() {
        return Transaction.with(
                TransactionId.from(getId()),
                AccountId.from(getAccountId()),
                getType(),
                getAmount(),
                Optional.ofNullable(getPaymentReference())
        );
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public TransactionType getType() {
        return type;
    }

    public Long getAmount() {
        return amount;
    }

    public void setAmount(Long amount) {
        this.amount = amount;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
