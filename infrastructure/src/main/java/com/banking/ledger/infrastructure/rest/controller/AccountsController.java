package com.banking.ledger.infrastructure.rest.controller;

import com.banking.ledger.application.account.transaction.create.CreateAccountTransactionInput;
import com.banking.ledger.application.account.transaction.create.CreateAccountTransactionUseCase;
import com.banking.ledger.application.account.transaction.list.ListAccountTransactionsInput;
import com.banking.ledger.application.account.transaction.list.ListAccountTransactionsUseCase;
import com.banking.ledger.domain.pagination.Pagination;
import com.banking.ledger.infrastructure.rest.AccountsAPI;
import com.banking.ledger.infrastructure.rest.request.CreateTransactionRequest;
import com.banking.ledger.infrastructure.rest.response.ListTransactionResponse;
import net.logstash.logback.argument.StructuredArguments;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;
import java.util.Optional;

@RestController
public class AccountsController implements AccountsAPI {

    private static final Logger LOGGER = LoggerFactory.getLogger(AccountsController.class);

    private final CreateAccountTransactionUseCase createTransferUseCase;
    private final ListAccountTransactionsUseCase listAccountTransactionsUseCase;

    @Autowired
    public AccountsController(
       final CreateAccountTransactionUseCase createTransferUseCase,
       final ListAccountTransactionsUseCase listAccountTransactionsUseCase
    ) {
        this.createTransferUseCase = Objects.requireNonNull(createTransferUseCase);
        this.listAccountTransactionsUseCase = Objects.requireNonNull(listAccountTransactionsUseCase);
    }

    @Override
    public ResponseEntity<?> createTransaction(String id, CreateTransactionRequest body) {
        final var input = CreateAccountTransactionInput.with(id, body.beneficiaryName(), body.amount(), Optional.ofNullable(body.paymentReference()));
        final var metadata = createTransferUseCase.execute(input);

        metadata.getValues().forEach((key, value) -> MDC.put(key, value.toString()));
        LOGGER.info("Successfully created transaction", StructuredArguments.entries(metadata.getValues()));
        MDC.clear();

        return ResponseEntity.noContent().build();
    }

    @Override
    public Pagination<ListTransactionResponse> listTransactions(String id, int page, int perPage, String direction) {
        final var input = ListAccountTransactionsInput.with(id, page, perPage, direction);
        final var output = listAccountTransactionsUseCase.execute(input);

        output.metadata().getValues().forEach((key, value) -> MDC.put(key, value.toString()));
        LOGGER.info("Successfully listed account transactions", StructuredArguments.entries(output.metadata().getValues()));
        MDC.clear();

        return output.pagination().map(ListTransactionResponse::from);
    }
}
