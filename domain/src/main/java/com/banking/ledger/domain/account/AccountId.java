package com.banking.ledger.domain.account;

import com.banking.ledger.domain.Identifier;

import java.util.Objects;
import java.util.UUID;

public class AccountId extends Identifier {

    private final UUID value;

    private AccountId(final UUID value) {
        this.value = Objects.requireNonNull(value);
    }

    public static AccountId unique() {
        return AccountId.from(UUID.randomUUID());
    }

    public static AccountId from(final UUID id) {
        return new AccountId(id);
    }

    public static AccountId from(final String id) {
        return new AccountId(UUID.fromString(id));
    }

    @Override
    public UUID getValue() {
        return this.value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        final AccountId that = (AccountId) o;
        return getValue().equals(that.getValue());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getValue());
    }
}
