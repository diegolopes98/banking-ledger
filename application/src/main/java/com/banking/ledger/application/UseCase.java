package com.banking.ledger.application;

public interface UseCase<IN, OUT> {
	OUT execute(IN input);
}