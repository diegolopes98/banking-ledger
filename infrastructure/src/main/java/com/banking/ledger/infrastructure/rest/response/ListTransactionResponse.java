package com.banking.ledger.infrastructure.rest.response;

import com.banking.ledger.application.account.transaction.list.ListAccountTransactionsOutput;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Optional;

public record ListTransactionResponse(
        @JsonProperty("id") String id,
        @JsonProperty("type") String type,
        @JsonProperty("amount") Long amount,
        @JsonProperty("paymentReference") Optional<String> paymentReference
) {
    public static ListTransactionResponse from(
            ListAccountTransactionsOutput useCaseOutput
    ){
        return new ListTransactionResponse(
                useCaseOutput.id().getValue().toString(),
                useCaseOutput.type().name(),
                useCaseOutput.amount(),
                useCaseOutput.paymentReference()
        );
    }
}
