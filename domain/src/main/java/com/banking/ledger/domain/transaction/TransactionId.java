package com.banking.ledger.domain.transaction;

import com.banking.ledger.domain.Identifier;

import java.util.Objects;
import java.util.UUID;

public class TransactionId extends Identifier {

    private final UUID value;

    private TransactionId(final UUID value) {
        this.value = Objects.requireNonNull(value);
    }

    public static TransactionId unique() {
        return TransactionId.from(UUID.randomUUID());
    }

    public static TransactionId from(final UUID id) {
        return new TransactionId(id);
    }

    public static TransactionId from(final String id) {
        return new TransactionId(UUID.fromString(id));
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
        final TransactionId that = (TransactionId) o;
        return getValue().equals(that.getValue());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getValue());
    }
}
