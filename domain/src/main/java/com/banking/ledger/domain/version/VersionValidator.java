package com.banking.ledger.domain.version;

import com.banking.ledger.domain.validation.Error;
import com.banking.ledger.domain.validation.ValidationHandler;
import com.banking.ledger.domain.validation.Validator;

import java.util.Objects;

public class VersionValidator extends Validator {

    private final Version version;

    protected VersionValidator(final Version version, final ValidationHandler handler) {
        super(handler);
        this.version = version;
    }

    @Override
    public void validate() {
        if (Objects.isNull(version) || Objects.isNull(version.number())) {
            this.handler().append(new Error("'version' must not be null"));
            return;
        }

        if (version.number() < 1) {
            this.handler().append(new Error("'version' must be greater than zero"));
        }
    }
}
