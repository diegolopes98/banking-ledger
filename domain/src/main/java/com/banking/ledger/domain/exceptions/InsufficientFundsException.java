package com.banking.ledger.domain.exceptions;

import java.util.Collections;

public class InsufficientFundsException extends DomainException {
	public InsufficientFundsException() {
		super("Insufficient funds to complete financial operation", Collections.emptyList());
	}
}
