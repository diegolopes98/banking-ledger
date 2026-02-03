package com.banking.ledger.infrastructure.adapter.account;

import com.banking.ledger.domain.account.Account;
import com.banking.ledger.domain.account.AccountId;
import com.banking.ledger.domain.account.AccountWriteGateway;
import com.banking.ledger.domain.currency.Currency;
import com.banking.ledger.infrastructure.adapter.account.persistence.AccountJpaEntity;
import com.banking.ledger.infrastructure.adapter.account.persistence.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

@Component
public class AccountJpaWriteGateway implements AccountWriteGateway {

    private final AccountRepository accountRepository;

    @Autowired
    public AccountJpaWriteGateway(
            final AccountRepository accountRepository
    ) {
        this.accountRepository = Objects.requireNonNull(accountRepository);
    }

    @Override
    public Optional<Account> findById(AccountId id) {
        return this.accountRepository.findByIdForUpdate(id.getValue()).map(AccountJpaEntity::toDomain);
    }

    @Override
    public Optional<Account> findByFullNameAndCurrency(String fullName, Currency currency) {
        return this.accountRepository
                .findByFullNameAndCurrencyForUpdate(fullName, currency)
                .map(AccountJpaEntity::toDomain);
    }

    @Override
    public Account update(Account account) {
        final var entity = AccountJpaEntity.from(account);
        entity.setUpdatedAt(Instant.now());
        return this.accountRepository.save(entity).toDomain();
    }
}
