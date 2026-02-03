package com.banking.ledger.infrastructure.adapter.transaction;

import com.banking.ledger.domain.account.AccountId;
import com.banking.ledger.domain.pagination.Pagination;
import com.banking.ledger.domain.pagination.Query;
import com.banking.ledger.domain.transaction.Transaction;
import com.banking.ledger.domain.transaction.TransactionReadGateway;
import com.banking.ledger.infrastructure.adapter.transaction.persistence.TransactionJpaEntity;
import com.banking.ledger.infrastructure.adapter.transaction.persistence.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class TransactionJpaReadGateway implements TransactionReadGateway {

    private final TransactionRepository transactionRepository;

    @Autowired
    public TransactionJpaReadGateway(
            final TransactionRepository transactionRepository
    ) {
        this.transactionRepository = Objects.requireNonNull(transactionRepository);
    }

    @Override
    public Pagination<Transaction> findAllByAccountId(AccountId accountId, Query query) {
        final var page = PageRequest.of(
                query.page(),
                query.perPage(),
                Sort.by(Sort.Direction.fromString(query.direction().name()), "createdAt")
        );

        final Specification<TransactionJpaEntity> spec =
                (root, _, criteriaBuilder) ->
                    criteriaBuilder.equal(root.get("accountId"), accountId.getValue());

        final var result = this.transactionRepository.findAll(spec, page);

        return new Pagination<>(
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getContent().stream()
                        .map(TransactionJpaEntity::toDomain)
                        .toList()
        );
    }
}
