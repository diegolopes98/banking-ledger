package com.banking.ledger.domain.account;

import java.util.Optional;

public interface AccountReadGateway {
    Optional<Account> findById(AccountId id);
}
