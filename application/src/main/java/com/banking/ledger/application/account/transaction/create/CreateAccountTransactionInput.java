package com.banking.ledger.application.account.transaction.create;

import com.banking.ledger.domain.account.AccountId;

import java.util.Optional;

public record CreateAccountTransactionInput(
        AccountId sourceAccountId,
        String beneficiaryName,
        Long amount,
        Optional<String> paymentReference
) {
    public static CreateAccountTransactionInput with(
            final String sourceAccountId,
            final String beneficiaryName,
            final Long amount,
            final Optional<String> paymentReference
    ) {
        return new CreateAccountTransactionInput(
                AccountId.from(sourceAccountId),
                beneficiaryName,
                amount,
                paymentReference
        );
    }
}
