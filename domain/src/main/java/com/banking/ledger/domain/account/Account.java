package com.banking.ledger.domain.account;

import com.banking.ledger.domain.Entity;
import com.banking.ledger.domain.balance.Balance;
import com.banking.ledger.domain.currency.Currency;
import com.banking.ledger.domain.exceptions.InsufficientFundsException;
import com.banking.ledger.domain.exceptions.NegativeDeltaException;
import com.banking.ledger.domain.exceptions.NotificationException;
import com.banking.ledger.domain.validation.ValidationHandler;
import com.banking.ledger.domain.validation.handler.NotificationValidationHandler;
import com.banking.ledger.domain.version.Version;

public class Account extends Entity<AccountId> {

    private String fullName;
    private AccountType type;
    private Currency currency;
    private Balance balance;
    private Version version;

    protected Account(
            final AccountId accountId,
            final String fullName,
            final AccountType type,
            final Currency currency,
            final Balance balance,
            final Version version
    ) {
        super(accountId);
        this.fullName = fullName;
        this.type = type;
        this.currency = currency;
        this.balance = balance;
        this.version = version;
        selfValidate();
    }

    public static Account newAccount(
            final String fullName,
            final AccountType type,
            final Currency currency,
            final Balance balance
    ) {
        final var id = AccountId.unique();
        final var version = new Version(1L);
        return new Account(id, fullName, type, currency, balance, version);
    }

    public static Account with(
            final AccountId id,
            final String fullName,
            final AccountType type,
            final Currency currency,
            final Balance balance,
            final Version version
    ) {
        return new Account(id, fullName, type, currency, balance, version);
    }

    @Override
    public void validate(ValidationHandler handler) {
        new AccountValidator(this, handler).validate();
    }

    private void selfValidate() {
        final var notificationHandler = NotificationValidationHandler.create();

        validate(notificationHandler);

        if (notificationHandler.hasErrors()) {
            throw new NotificationException("Failed to validate Account", notificationHandler);
        }
    }

    public void credit(Long delta) {
        if (delta < 0) throw new NegativeDeltaException();
        this.balance = this.balance.credit(delta);
        this.version = this.version.increase();
    }

    public void debit(Long delta) {
        if (delta < 0) throw new NegativeDeltaException();
        final var newBalance = this.balance.debit(delta);
        if (newBalance.amount() < 0) throw new InsufficientFundsException();
        this.balance = newBalance;
        this.version = this.version.increase();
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

    public Balance getBalance() {
        return balance;
    }

    public Version getVersion() {
        return version;
    }
}
