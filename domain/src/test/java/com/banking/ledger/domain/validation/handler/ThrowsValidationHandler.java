package com.banking.ledger.domain.validation.handler;

import com.banking.ledger.domain.exceptions.DomainException;
import com.banking.ledger.domain.validation.Error;
import com.banking.ledger.domain.validation.ValidationHandler;

import java.util.List;

public class ThrowsValidationHandler implements ValidationHandler {
	@Override
	public ValidationHandler append(final Error error) {
		throw DomainException.with(error);
	}

	@Override
	public <T> T validate(Validation<T> validation) {
		try {
			return validation.validate();
		} catch (final Exception e) {
			throw DomainException.with(new Error(e.getMessage()));
		}
	}

	@Override
	public List<Error> getErrors() {
		return List.of();
	}
}
