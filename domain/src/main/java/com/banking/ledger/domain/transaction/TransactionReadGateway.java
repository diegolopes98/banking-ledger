package com.banking.ledger.domain.transaction;

import com.banking.ledger.domain.account.AccountId;
import com.banking.ledger.domain.pagination.Pagination;
import com.banking.ledger.domain.pagination.Query;

public interface TransactionReadGateway {
    Pagination<Transaction> findAllByAccountId(AccountId accountId, Query query);
}
