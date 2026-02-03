package com.banking.ledger.application.exception;

import com.banking.ledger.application.metadata.Metadata;
import com.banking.ledger.domain.exceptions.DomainException;
import com.banking.ledger.domain.exceptions.NoStackTraceException;

public class UseCaseDomainException extends NoStackTraceException {

    private final Metadata metadata;
    private final DomainException domainException;

    public UseCaseDomainException(DomainException domainException, Metadata metadata) {
        super(domainException.getMessage());
        this.metadata = metadata;
        this.domainException = domainException;
    }

    public Metadata getMetadata() {
        return metadata;
    }

    public DomainException getDomainException() {
        return this.domainException;
    }
}
