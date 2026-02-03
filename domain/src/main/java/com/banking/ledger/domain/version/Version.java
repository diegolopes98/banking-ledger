package com.banking.ledger.domain.version;

import com.banking.ledger.domain.validation.Validated;
import com.banking.ledger.domain.validation.ValidationHandler;

import java.util.Objects;

public record Version(Long number) implements Validated {
    public Version increase() {
        return new Version(number + 1);
    }

    @Override
    public void validate(ValidationHandler handler) {
        new VersionValidator(this, handler).validate();
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass())
            return false;
        Version version = (Version) o;
        return Objects.equals(number, version.number);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(number);
    }
}
