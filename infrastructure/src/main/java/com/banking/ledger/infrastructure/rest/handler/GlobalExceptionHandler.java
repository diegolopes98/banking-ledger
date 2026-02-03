package com.banking.ledger.infrastructure.rest.handler;

import com.banking.ledger.application.exception.UseCaseDomainException;
import com.banking.ledger.application.exception.UseCaseRuntimeException;
import com.banking.ledger.domain.exceptions.NotFoundException;
import jakarta.validation.ConstraintViolationException;
import net.logstash.logback.argument.StructuredArguments;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import static com.banking.ledger.infrastructure.rest.handler.ProblemDetailFactory.create;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(UseCaseDomainException.class)
    public ResponseEntity<ProblemDetail> handleUseCaseDomainException(
            final UseCaseDomainException ex
    ) {
        final var domainException = ex.getDomainException();
        final var metadata = ex.getMetadata().getValues();

        metadata.forEach((key, value) -> MDC.put(key, value.toString()));
        LOGGER.warn(domainException.getMessage(), StructuredArguments.entries(metadata));
        MDC.clear();

        if (domainException instanceof NotFoundException) {
            final var problem = create(
                    HttpStatus.NOT_FOUND,
                    HttpStatus.NOT_FOUND.getReasonPhrase(),
                    domainException.getMessage(),
                    domainException.getErrors(),
                    ex.getMetadata()
            );

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
        }

        final var problem = create(
                HttpStatus.UNPROCESSABLE_CONTENT,
                HttpStatus.UNPROCESSABLE_CONTENT.getReasonPhrase(),
                domainException.getMessage(),
                domainException.getErrors(),
                ex.getMetadata()
        );

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(problem);
    }

    @ExceptionHandler(UseCaseRuntimeException.class)
    public ResponseEntity<ProblemDetail> handleUseCaseRuntimeException(
            final UseCaseRuntimeException ex
    ) {
        final var metadata = ex.getMetadata().getValues();

        metadata.forEach((key, value) -> MDC.put(key, value.toString()));
        LOGGER.error(ex.getMessage(), StructuredArguments.entries(metadata));
        MDC.clear();

        final var problem = create(
                HttpStatus.INTERNAL_SERVER_ERROR,
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                ex.getMessage(),
                null,
                ex.getMetadata()
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problem);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleValidationException(ConstraintViolationException ex) {
        var violations = ex.getConstraintViolations().stream()
                .map(violation -> {
                    String propertyPath = violation.getPropertyPath().toString();
                    String message = violation.getMessage();
                    return propertyPath + ": " + message;
                })
                .toList();

        LOGGER.warn("Validation error occurred", ex);

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Invalid request parameters"
        );
        problemDetail.setTitle("Validation Error");
        problemDetail.setProperty("violations", violations);

        return problemDetail;
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ProblemDetail> handleHandlerMethodValidationException(
            final HandlerMethodValidationException ex
    ) {
        LOGGER.warn("Method validation error occurred", ex);

        final var problem = create(
                HttpStatus.BAD_REQUEST,
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                "Invalid request parameters"
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problem);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgumentException(IllegalArgumentException ex) {
        LOGGER.warn("Validation error occurred", ex);

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Illegal argument exception"
        );
        problemDetail.setTitle("Validation Error");
        problemDetail.setProperty("localizedMessage", ex.getLocalizedMessage());

        return problemDetail;
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ProblemDetail> handleNoResourceFoundException(
            final NoResourceFoundException ex
    ) {
        LOGGER.warn("Resource not found");

        final var problem = create(
                HttpStatus.NOT_FOUND,
                HttpStatus.NOT_FOUND.getReasonPhrase(),
                "The requested resource was not found"
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpectedException(
            final Exception ex
    ) {
        LOGGER.error("An unexpected error occurred", ex);

        final var problem = create(
                HttpStatus.INTERNAL_SERVER_ERROR,
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                "An unexpected error occurred"
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problem);
    }
}
