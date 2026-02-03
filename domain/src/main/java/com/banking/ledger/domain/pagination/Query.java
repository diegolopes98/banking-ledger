package com.banking.ledger.domain.pagination;

public record Query(
		int page,
		int perPage,
		Direction direction
) {
    public static Query with(
            int page,
            int perPage,
            String direction
    ) {
        return new Query(page, perPage, Direction.valueOf(direction));
    }
}
