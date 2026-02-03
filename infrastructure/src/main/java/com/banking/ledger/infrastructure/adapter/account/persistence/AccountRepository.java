package com.banking.ledger.infrastructure.adapter.account.persistence;

import com.banking.ledger.domain.currency.Currency;
import jakarta.persistence.LockModeType;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface AccountRepository extends JpaRepository<AccountJpaEntity, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Account a WHERE a.id = :id")
    Optional<AccountJpaEntity> findByIdForUpdate(@Param("id") @NonNull UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Account a WHERE a.fullName = :fullName AND a.currency = :currency")
    Optional<AccountJpaEntity> findByFullNameAndCurrencyForUpdate(
            @Param("fullName") @NonNull String fullName,
            @Param("currency") @NonNull Currency currency
    );
}
