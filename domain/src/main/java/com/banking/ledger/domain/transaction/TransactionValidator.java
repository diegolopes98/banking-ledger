package com.banking.ledger.domain.transaction;

import com.banking.ledger.domain.validation.Error;
import com.banking.ledger.domain.validation.ValidationHandler;
import com.banking.ledger.domain.validation.Validator;

import java.util.Objects;

public class TransactionValidator extends Validator {
    private static final int PAYMENT_REFERENCE_MAX_LENGTH = 255;

    private final Transaction transaction;

    public TransactionValidator(final Transaction transaction, final ValidationHandler handler)  {
        super(handler);
        this.transaction = transaction;
    }

    @Override
    public void validate() {
        checkTransactionTypeConstraints();
        checkAmountConstraints();
        checkPaymentReferenceConstraints();
    }

    private void checkTransactionTypeConstraints() {
        final var type = this.transaction.getType();
        if (Objects.isNull(type)) {
            this.handler().append(new Error("'type' should not be null"));
        }
    }

    private void checkAmountConstraints() {
        final var amount = this.transaction.getAmount();
        if (Objects.isNull(amount)) {
            this.handler().append(new Error("'amount' should not be null"));
            return;
        }

        if (amount < 0L) {
            this.handler().append(new Error("'amount' should not be negative"));
            return;
        }

        if (amount == 0L) {
            this.handler().append(new Error("'amount' should not be zero"));
        }
    }

    private void checkPaymentReferenceConstraints() {
        final var paymentReference = this.transaction.getPaymentReference();

        if(paymentReference.isPresent() && paymentReference.get().length() > PAYMENT_REFERENCE_MAX_LENGTH) {
            this.handler().append(new Error("'paymentReference' must be between less than 255 characters"));
        }
    }
}
