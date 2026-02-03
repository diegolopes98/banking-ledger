package com.banking.ledger.infrastructure.configuration.usecase;

import com.banking.ledger.application.account.transaction.create.CreateAccountTransactionUseCase;
import com.banking.ledger.application.account.transaction.create.CreateAccountTransactionUseCaseImpl;
import com.banking.ledger.domain.account.AccountWriteGateway;
import com.banking.ledger.domain.transaction.TransactionWriteGateway;
import com.banking.ledger.infrastructure.adapter.account.TransactionalCreateAccountTransactionUseCaseImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class CreateAccountTransactionUseCaseConfig {
    @Bean
    public CreateAccountTransactionUseCaseImpl createAccountTransactionUseCaseImpl(
            final AccountWriteGateway accountGateway,
            final TransactionWriteGateway transactionGateway
    ) {
        return new CreateAccountTransactionUseCaseImpl(accountGateway, transactionGateway);
    }

    @Bean
    @Primary
    public CreateAccountTransactionUseCase transactionalCreateAccountTransactionUseCaseImpl(
            final CreateAccountTransactionUseCaseImpl delegate
    ) {
        return new TransactionalCreateAccountTransactionUseCaseImpl(delegate);
    }
}
