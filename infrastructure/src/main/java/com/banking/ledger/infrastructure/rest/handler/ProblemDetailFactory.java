package com.banking.ledger.infrastructure.rest.handler;

import com.banking.ledger.application.metadata.Metadata;
import com.banking.ledger.domain.validation.Error;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import java.util.List;

public final class ProblemDetailFactory {

    private ProblemDetailFactory() {
    }

    public static ProblemDetail create(
            final HttpStatus status,
            final String title,
            final String detail
    ) {
        final var problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        return problem;
    }

    public static ProblemDetail create(
            final HttpStatus status,
            final String title,
            final String detail,
            final List<Error> errors,
            final Metadata metadata
    ) {
        final var problem = create(status, title, detail);

        if (errors != null && !errors.isEmpty()) {
            final var errorMessages = errors.stream()
                    .map(Error::message)
                    .toList();
            problem.setProperty("errors", errorMessages);
        }

        if (metadata != null) {
            problem.setProperty("metadata", metadata.getValues());
        }

        return problem;
    }
}
