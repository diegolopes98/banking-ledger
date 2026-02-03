package com.banking.ledger.infrastructure.adapter.account.persistence;

import com.banking.ledger.domain.account.Account;
import com.banking.ledger.domain.account.AccountId;
import com.banking.ledger.domain.account.AccountType;
import com.banking.ledger.domain.balance.Balance;
import com.banking.ledger.domain.currency.Currency;
import com.banking.ledger.domain.version.Version;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity(name = "Account")
@Table(name = "accounts", schema = "ledger")
public class AccountJpaEntity {

    @Id
    private UUID id;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "type", nullable = false, columnDefinition = "ledger.account_type")
    private AccountType type;

    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "currency", nullable = false, columnDefinition = "ledger.currency")
    private Currency currency;

    @Column(name = "balance", nullable = false)
    private Long balance;

    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public AccountJpaEntity() {}

    private AccountJpaEntity(
            final UUID id,
            final String fullName,
            final AccountType type,
            final Currency currency,
            final Long balance,
            final Long version
    ) {
        this.id = id;
        this.fullName = fullName;
        this.type = type;
        this.currency = currency;
        this.balance = balance;
        this.version = version;
    }

    public static AccountJpaEntity from(final Account account) {
        return new AccountJpaEntity(
                account.getId().getValue(),
                account.getFullName(),
                account.getType(),
                account.getCurrency(),
                account.getBalance().amount(),
                account.getVersion().number()
        );
    }

    public Account toDomain() {
        return Account.with(
                AccountId.from(getId()),
                getFullName(),
                getType(),
                getCurrency(),
                new Balance(getBalance()),
                new Version(getVersion())
        );
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public AccountType getType() {
        return type;
    }

    public Currency getCurrency() {
        return currency;
    }

    public Long getBalance() {
        return balance;
    }

    public Long getVersion() {
        return version;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
