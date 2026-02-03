package com.banking.ledger.application.exception;

import com.banking.ledger.application.metadata.Metadata;
import com.banking.ledger.domain.exceptions.NoStackTraceException;

public class UseCaseRuntimeException extends NoStackTraceException {

    private final Metadata metadata;
    private final RuntimeException exception;

    public UseCaseRuntimeException(RuntimeException exception, Metadata metadata) {
        super(exception.getMessage());
        this.metadata = metadata;
        this.exception = exception;
    }

    public Metadata getMetadata() {
        return metadata;
    }

    public RuntimeException getException() {
        return this.exception;
    }
}
