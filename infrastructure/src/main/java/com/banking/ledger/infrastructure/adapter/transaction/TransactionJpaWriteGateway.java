package com.banking.ledger.infrastructure.adapter.transaction;

import com.banking.ledger.domain.transaction.Transaction;
import com.banking.ledger.domain.transaction.TransactionWriteGateway;
import com.banking.ledger.infrastructure.adapter.transaction.persistence.TransactionJpaEntity;
import com.banking.ledger.infrastructure.adapter.transaction.persistence.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Objects;

@Component
public class TransactionJpaWriteGateway implements TransactionWriteGateway {

    private final TransactionRepository transactionRepository;

    @Autowired
    public TransactionJpaWriteGateway(
            final TransactionRepository transactionRepository
    ) {
        this.transactionRepository = Objects.requireNonNull(transactionRepository);
    }

    @Override
    public Transaction create(Transaction transaction) {
        final var entity = TransactionJpaEntity.from(transaction);
        final var now = Instant.now();
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return this.transactionRepository.save(entity).toDomain();
    }
}
