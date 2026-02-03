package com.banking.ledger.domain.account;

import com.banking.ledger.domain.validation.Error;
import com.banking.ledger.domain.validation.ValidationHandler;
import com.banking.ledger.domain.validation.Validator;

import java.util.Objects;

public class AccountValidator extends Validator {
    private static final int FULL_NAME_MAX_LENGTH = 255;
    private static final int FULL_NAME_MIN_LENGTH = 4;

    private final Account account;

    public AccountValidator(final Account account, final ValidationHandler handler) {
        super(handler);
        this.account = account;
    }

    @Override
    public void validate() {
        checkFullNameConstraints();
        checkTypeConstraints();
        checkCurrencyConstraints();
        checkBalanceConstraints();
        checkVersionConstraints();
    }

    private void checkFullNameConstraints() {
        final var name = this.account.getFullName();
        if (Objects.isNull(name)) {
            this.handler().append(new Error("'fullName' should not be null"));
            return;
        }

        if (name.isBlank()) {
            this.handler().append(new Error("'fullName' should not be empty"));
            return;
        }

        final int length = name.trim().length();
        if (length > FULL_NAME_MAX_LENGTH || length < FULL_NAME_MIN_LENGTH) {
            this.handler().append(new Error("'fullName' must be between 4 and 255 characters"));
            return;
        }

        final String[] names = name.trim().split(" ");
        if(names.length < 2) {
            this.handler().append(new Error("'fullName' must have a last name"));
        }
    }

    private void checkTypeConstraints() {
        final var type = this.account.getType();
        if (Objects.isNull(type)) {
            this.handler().append(new Error("'type' must not be null"));
        }
    }

    private void checkCurrencyConstraints() {
        final var currency = this.account.getCurrency();
        if (Objects.isNull(currency)) {
            this.handler().append(new Error("'currency' must not be null"));
        }
    }

    private void checkBalanceConstraints() {
        final var balance = this.account.getBalance();
        balance.validate(this.handler());
    }

    private void checkVersionConstraints() {
        final var version = this.account.getVersion();
        version.validate(this.handler());
    }
}
