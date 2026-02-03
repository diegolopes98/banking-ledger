package com.banking.ledger.application.account.transaction.list;

import com.banking.ledger.domain.transaction.Transaction;
import com.banking.ledger.domain.transaction.TransactionId;
import com.banking.ledger.domain.transaction.TransactionType;

import java.util.Optional;

public record ListAccountTransactionsOutput(
        TransactionId id,
        TransactionType type,
        Long amount,
        Optional<String>paymentReference
) {
    public static ListAccountTransactionsOutput from(final Transaction transaction) {
        return new ListAccountTransactionsOutput(
                transaction.getId(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getPaymentReference()
        );
    }
}
