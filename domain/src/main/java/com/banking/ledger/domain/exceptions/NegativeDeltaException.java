package com.banking.ledger.domain.exceptions;

import java.util.Collections;

public class NegativeDeltaException extends DomainException {
    public NegativeDeltaException() {
        super("Invalid Delta for financial operation", Collections.emptyList());
    }
}
