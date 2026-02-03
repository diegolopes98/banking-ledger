package com.banking.ledger.infrastructure.rest.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CreateTransactionRequest(
        @JsonProperty("beneficiaryName") String beneficiaryName,
        @JsonProperty("amount") Long amount,
        @JsonProperty("paymentReference") String paymentReference
) {
}
