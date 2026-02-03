package com.banking.ledger.domain.transaction;

import com.banking.ledger.domain.Entity;
import com.banking.ledger.domain.account.AccountId;
import com.banking.ledger.domain.exceptions.NotificationException;
import com.banking.ledger.domain.validation.ValidationHandler;
import com.banking.ledger.domain.validation.handler.NotificationValidationHandler;

import java.util.Optional;

public class Transaction extends Entity<TransactionId> {

    private final AccountId accountId;
    private final TransactionType type;
    private final Long amount;
    private final Optional<String> paymentReference;

    protected Transaction(
            final TransactionId transactionId,
            final AccountId accountId,
            final TransactionType type,
            final Long amount,
            final Optional<String> paymentReference
    ) {
        super(transactionId);
        this.accountId = accountId;
        this.type = type;
        this.amount = amount;
        this.paymentReference = paymentReference;
        selfValidate();
    }

    public static Transaction newTransaction(
            final AccountId accountId,
            final TransactionType type,
            final Long amount,
            final Optional<String> paymentReference
    ) {
        final var id = TransactionId.unique();
        return new Transaction(id, accountId, type, amount, paymentReference);
    }

    public static Transaction with(
            final TransactionId id,
            final AccountId accountId,
            final TransactionType type,
            final Long amount,
            final Optional<String> paymentReference
    ) {
        return new Transaction(id, accountId, type, amount, paymentReference);
    }

    @Override
    public void validate(ValidationHandler handler) {
        new TransactionValidator(this, handler).validate();
    }

    private void selfValidate() {
        final var notificationHandler = NotificationValidationHandler.create();

        validate(notificationHandler);

        if (notificationHandler.hasErrors()) {
            throw new NotificationException("Failed to validate Transaction", notificationHandler);
        }
    }

    public AccountId getAccountId() {
        return accountId;
    }

    public TransactionType getType() {
        return type;
    }

    public Long getAmount() {
        return amount;
    }

    public Optional<String> getPaymentReference() {
        return paymentReference;
    }
}
