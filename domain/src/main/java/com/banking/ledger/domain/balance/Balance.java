package com.banking.ledger.domain.balance;

import com.banking.ledger.domain.validation.Validated;
import com.banking.ledger.domain.validation.ValidationHandler;

import java.util.Objects;

public record Balance(Long amount) implements Validated {
    public Balance credit(Long delta) {
        return new Balance(amount + delta);
    }

    public Balance debit(Long delta) {
        return new Balance(amount - delta);
    }

    @Override
    public void validate(ValidationHandler handler) {
        new BalanceValidator(this, handler).validate();
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass())
            return false;
        Balance balance = (Balance) o;
        return Objects.equals(amount(), balance.amount());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(amount());
    }
}
