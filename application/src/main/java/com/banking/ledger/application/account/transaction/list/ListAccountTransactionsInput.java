package com.banking.ledger.application.account.transaction.list;

import com.banking.ledger.domain.account.AccountId;
import com.banking.ledger.domain.pagination.Query;

public record ListAccountTransactionsInput(
        AccountId accountId,
        Query query
) {
    public static ListAccountTransactionsInput with(
            final String id,
            final int page,
            final int perPage,
            final String direction
    ) {
        return new ListAccountTransactionsInput(
                AccountId.from(id),
                Query.with(page, perPage, direction)
        );
    }
}
