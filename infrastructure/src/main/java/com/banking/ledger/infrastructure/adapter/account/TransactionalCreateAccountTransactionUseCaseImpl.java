package com.banking.ledger.infrastructure.adapter.account;

import com.banking.ledger.application.account.transaction.create.CreateAccountTransactionInput;
import com.banking.ledger.application.account.transaction.create.CreateAccountTransactionUseCase;
import com.banking.ledger.application.account.transaction.create.CreateAccountTransactionUseCaseImpl;
import com.banking.ledger.application.metadata.Metadata;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

public class TransactionalCreateAccountTransactionUseCaseImpl implements CreateAccountTransactionUseCase {

    private final CreateAccountTransactionUseCaseImpl delegate;

    public TransactionalCreateAccountTransactionUseCaseImpl(
            final CreateAccountTransactionUseCaseImpl delegate
    ) {
        this.delegate = Objects.requireNonNull(delegate);
    }

    @Override
    @Transactional(readOnly = false)
    public Metadata execute(CreateAccountTransactionInput input) {
        return delegate.execute(input);
    }
}
