package com.banking.ledger.application.account.transaction.list;

import com.banking.ledger.application.UseCase;
import com.banking.ledger.application.pagination.PaginationOutput;

public interface ListAccountTransactionsUseCase
    extends UseCase<ListAccountTransactionsInput, PaginationOutput<ListAccountTransactionsOutput>> {
}
