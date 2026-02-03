package com.banking.ledger.domain.balance;

import com.banking.ledger.domain.validation.Error;
import com.banking.ledger.domain.validation.ValidationHandler;
import com.banking.ledger.domain.validation.Validator;

import java.util.Objects;

public class BalanceValidator extends Validator {

    private final Balance balance;

    protected BalanceValidator(final Balance balance, final ValidationHandler handler) {
        super(handler);
        this.balance = balance;
    }


    @Override
    public void validate() {
        if (Objects.isNull(balance) || Objects.isNull(balance.amount())) {
            this.handler().append(new Error("'balance' must not be null"));
            return;
        }

        if (balance.amount() < 0) {
            this.handler().append(new Error("'balance' must be positive"));
        }
    }
}
