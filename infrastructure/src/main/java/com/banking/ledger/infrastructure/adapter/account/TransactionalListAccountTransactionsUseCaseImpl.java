package com.banking.ledger.infrastructure.adapter.account;

import com.banking.ledger.application.account.transaction.list.ListAccountTransactionsInput;
import com.banking.ledger.application.account.transaction.list.ListAccountTransactionsOutput;
import com.banking.ledger.application.account.transaction.list.ListAccountTransactionsUseCase;
import com.banking.ledger.application.account.transaction.list.ListAccountTransactionsUseCaseImpl;
import com.banking.ledger.application.pagination.PaginationOutput;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

public class TransactionalListAccountTransactionsUseCaseImpl implements ListAccountTransactionsUseCase {

    private final ListAccountTransactionsUseCaseImpl delegate;

    public TransactionalListAccountTransactionsUseCaseImpl(
            final ListAccountTransactionsUseCaseImpl delegate
    ) {
        this.delegate = Objects.requireNonNull(delegate);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationOutput<ListAccountTransactionsOutput> execute(ListAccountTransactionsInput input) {
        return delegate.execute(input);
    }
}
