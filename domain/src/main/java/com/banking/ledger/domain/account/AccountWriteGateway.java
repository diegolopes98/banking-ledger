package com.banking.ledger.domain.account;

import com.banking.ledger.domain.currency.Currency;

import java.util.Optional;

public interface AccountWriteGateway {
    Optional<Account> findById(AccountId id);
    Optional<Account> findByFullNameAndCurrency(String fullName, Currency currency);
    Account update(Account account);
}
