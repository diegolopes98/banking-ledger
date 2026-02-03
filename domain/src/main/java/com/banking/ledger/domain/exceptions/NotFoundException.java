package com.banking.ledger.domain.exceptions;

import com.banking.ledger.domain.Entity;
import com.banking.ledger.domain.validation.Error;

import java.util.Collections;
import java.util.List;

public class NotFoundException extends DomainException {
	protected NotFoundException(
			String message,
			List<Error> errors
	) {
		super(message, errors);
	}

	public static NotFoundException with(
			final Class<? extends Entity<?>> entity
	) {
		final var message = "%s was not found".formatted(entity.getSimpleName());
		return new NotFoundException(message, Collections.emptyList());
	}
}
