package com.banking.ledger.domain.validation;

import java.util.List;

public interface ValidationHandler {

	ValidationHandler append(Error error);

	<T> T validate(Validation<T> validation);

	List<Error> getErrors();

	default boolean hasErrors() {
		return getErrors() != null && !getErrors().isEmpty();
	}

	interface Validation<T> {
		T validate();
	}
}
