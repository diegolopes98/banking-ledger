package com.banking.ledger.infrastructure.rest.handler;

import com.banking.ledger.application.metadata.Metadata;
import com.banking.ledger.domain.validation.Error;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProblemDetailFactoryTest {

    @Test
    void shouldCreateSimpleProblemDetail() {
        var problem = ProblemDetailFactory.create(
                HttpStatus.BAD_REQUEST,
                "Bad Request",
                "Invalid input"
        );

        assertEquals(400, problem.getStatus());
        assertEquals("Bad Request", problem.getTitle());
        assertEquals("Invalid input", problem.getDetail());
    }

    @Test
    void shouldCreateProblemDetailWithErrorsAndMetadata() {
        var errors = List.of(new Error("Error 1"), new Error("Error 2"));
        var metadata = Metadata.empty().add("key", "value");

        var problem = ProblemDetailFactory.create(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "Validation Error",
                "Request failed",
                errors,
                metadata
        );

        assertEquals(422, problem.getStatus());
        assertEquals("Validation Error", problem.getTitle());
        assertEquals("Request failed", problem.getDetail());
        assertTrue(problem.getProperties().containsKey("errors"));
        assertTrue(problem.getProperties().containsKey("metadata"));

        @SuppressWarnings("unchecked")
        var errorsList = (List<String>) problem.getProperties().get("errors");
        assertEquals(2, errorsList.size());
    }

    @Test
    void shouldNotAddErrorsWhenNull() {
        var metadata = Metadata.empty().add("key", "value");

        var problem = ProblemDetailFactory.create(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error",
                "Message",
                null,
                metadata
        );

        assertFalse(problem.getProperties().containsKey("errors"));
        assertTrue(problem.getProperties().containsKey("metadata"));
    }

    @Test
    void shouldNotAddErrorsWhenEmpty() {
        var metadata = Metadata.empty().add("key", "value");

        var problem = ProblemDetailFactory.create(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error",
                "Message",
                List.of(),
                metadata
        );

        assertFalse(problem.getProperties().containsKey("errors"));
        assertTrue(problem.getProperties().containsKey("metadata"));
    }

    @Test
    void shouldNotAddMetadataWhenNull() {
        var errors = List.of(new Error("Error"));

        var problem = ProblemDetailFactory.create(
                HttpStatus.NOT_FOUND,
                "Not Found",
                "Resource not found",
                errors,
                null
        );

        assertTrue(problem.getProperties().containsKey("errors"));
        assertFalse(problem.getProperties().containsKey("metadata"));
    }
}
