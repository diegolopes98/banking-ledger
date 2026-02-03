package com.banking.ledger.domain.transaction;

public interface TransactionWriteGateway {
    Transaction create(Transaction transaction);
}
