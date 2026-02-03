package com.banking.ledger.domain.exceptions;

public class NoStackTraceException extends RuntimeException {

	public NoStackTraceException(String message) {
		this(message, null);
	}

	private NoStackTraceException(String message, Throwable cause) {
		super(message, cause, true, false);
	}
}
