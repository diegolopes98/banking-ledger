package com.banking.ledger.application.pagination;

import com.banking.ledger.application.metadata.Metadata;
import com.banking.ledger.domain.pagination.Pagination;

public record PaginationOutput<T>(
        Pagination<T> pagination,
        Metadata metadata
) {
    public static <T> PaginationOutput<T> with(Pagination<T> pagination, Metadata metadata) {
        return new PaginationOutput<>(pagination, metadata);
    }
}
