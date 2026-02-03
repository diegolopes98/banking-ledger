package com.banking.ledger.infrastructure.configuration.usecase;

import com.banking.ledger.application.account.transaction.list.ListAccountTransactionsUseCase;
import com.banking.ledger.application.account.transaction.list.ListAccountTransactionsUseCaseImpl;
import com.banking.ledger.domain.account.AccountReadGateway;
import com.banking.ledger.domain.transaction.TransactionReadGateway;
import com.banking.ledger.infrastructure.adapter.account.TransactionalListAccountTransactionsUseCaseImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class ListAccountTransactionsUseCaseConfig {
    @Bean
    public ListAccountTransactionsUseCaseImpl accountTransactionsListUseCaseImpl(
            final AccountReadGateway accountReadGateway,
            final TransactionReadGateway transactionGateway
    ) {
        return new ListAccountTransactionsUseCaseImpl(accountReadGateway, transactionGateway);
    }

    @Bean
    @Primary
    public ListAccountTransactionsUseCase transactionalAccountTransactionsListUseCase(
            final ListAccountTransactionsUseCaseImpl delegate
    ) {
        return new TransactionalListAccountTransactionsUseCaseImpl(delegate);
    }
}
