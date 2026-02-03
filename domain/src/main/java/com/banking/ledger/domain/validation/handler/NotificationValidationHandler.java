package com.banking.ledger.domain.validation.handler;

import com.banking.ledger.domain.exceptions.DomainException;
import com.banking.ledger.domain.validation.Error;
import com.banking.ledger.domain.validation.ValidationHandler;

import java.util.ArrayList;
import java.util.List;

public class NotificationValidationHandler implements ValidationHandler {

	private final List<Error> errors;

	private NotificationValidationHandler(final List<Error> errors) {
		this.errors = errors;
	}

	public static NotificationValidationHandler create() {
		return new NotificationValidationHandler(new ArrayList<>());
	}

	@Override
	public NotificationValidationHandler append(Error error) {
		this.errors.add(error);
		return this;
	}

	@Override
	public <T> T validate(Validation<T> validation) {
		try {
			return validation.validate();
		} catch (final DomainException e) {
			this.errors.addAll(e.getErrors());
		} catch (final Throwable t) {
			this.errors.add(new Error(t.getMessage()));
		}
		return null;
	}

	@Override
	public List<Error> getErrors() {
		return this.errors;
	}
}
