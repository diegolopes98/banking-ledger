package com.banking.ledger.application.account.transaction.list;

import com.banking.ledger.application.exception.UseCaseDomainException;
import com.banking.ledger.application.exception.UseCaseRuntimeException;
import com.banking.ledger.application.metadata.Metadata;
import com.banking.ledger.application.pagination.PaginationOutput;
import com.banking.ledger.domain.account.Account;
import com.banking.ledger.domain.account.AccountReadGateway;
import com.banking.ledger.domain.exceptions.DomainException;
import com.banking.ledger.domain.exceptions.NotFoundException;
import com.banking.ledger.domain.transaction.TransactionReadGateway;

import java.util.Objects;

public class ListAccountTransactionsUseCaseImpl implements ListAccountTransactionsUseCase {

    private final AccountReadGateway accountReadGateway;
    private final TransactionReadGateway transactionReadGateway;

    public ListAccountTransactionsUseCaseImpl(
            final AccountReadGateway accountReadGateway,
            final TransactionReadGateway transactionReadGateway
    ) {
        this.accountReadGateway = Objects.requireNonNull(accountReadGateway);
        this.transactionReadGateway = Objects.requireNonNull(transactionReadGateway);
    }

    @Override
    public PaginationOutput<ListAccountTransactionsOutput> execute(ListAccountTransactionsInput input) {
        final var md = Metadata.empty();

        md.add("account.id", input.accountId().getValue().toString());
        md.add("query.page", input.query().page());
        md.add("query.perPage", input.query().perPage());
        md.add("query.direction", input.query().direction().name());

        try {
            final var _ = this.accountReadGateway.findById(input.accountId())
                    .orElseThrow(() -> NotFoundException.with(Account.class));
            final var result = this.transactionReadGateway.findAllByAccountId(input.accountId(), input.query())
                    .map(ListAccountTransactionsOutput::from);
            return PaginationOutput.with(result, md);
        } catch (DomainException e) {
            throw new UseCaseDomainException(e, md);
        } catch (RuntimeException e) {
            throw new UseCaseRuntimeException(e, md);
        }
    }
}
