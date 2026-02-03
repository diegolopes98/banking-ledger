package com.banking.ledger.infrastructure.adapter.account;

import com.banking.ledger.domain.account.Account;
import com.banking.ledger.domain.account.AccountId;
import com.banking.ledger.domain.account.AccountReadGateway;
import com.banking.ledger.infrastructure.adapter.account.persistence.AccountJpaEntity;
import com.banking.ledger.infrastructure.adapter.account.persistence.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Optional;

@Component
public class AccountReadJpaGateway implements AccountReadGateway {

    private final AccountRepository accountRepository;

    @Autowired
    public AccountReadJpaGateway(
            final AccountRepository accountRepository
    ) {
        this.accountRepository = Objects.requireNonNull(accountRepository);
    }

    @Override
    public Optional<Account> findById(AccountId id) {
        return this.accountRepository.findById(id.getValue()).map(AccountJpaEntity::toDomain);
    }
}
