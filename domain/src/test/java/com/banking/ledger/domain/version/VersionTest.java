package com.banking.ledger.domain.version;

import com.banking.ledger.domain.validation.handler.NotificationValidationHandler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class VersionTest {

    @Test
    public void givenPositiveVersion_whenIncreasing_shouldReturnVersionIncreased(){
        final var actualNumber = 1L;
        final var actualVersion = new Version(actualNumber);

        final var expectedNumber = actualNumber + 1;

        assertEquals(expectedNumber, actualVersion.increase().number());
    }

    @Test
    public void givenZeroVersion_whenIncreasing_shouldReturnVersionIncreased(){
        final var actualNumber = 0L;
        final var actualVersion = new Version(actualNumber);

        final var expectedNumber = actualNumber + 1;

        assertEquals(expectedNumber, actualVersion.increase().number());
    }

    @Test
    public void givenNegativeVersion_whenIncreasing_shouldReturnVersionIncreased(){
        final var actualNumber = -1L;
        final var actualVersion = new Version(actualNumber);

        final var expectedNumber = actualNumber + 1;

        assertEquals(expectedNumber, actualVersion.increase().number());
    }

    @Test
    public void givenValidVersion_whenValidatingWithNotificationHandler_shouldNotHaveErrors() {
        final var actualNumber = 1L;
        final var actualVersion = new Version(actualNumber);
        final var handler = NotificationValidationHandler.create();

        actualVersion.validate(handler);

        assertTrue(handler.getErrors().isEmpty());
    }

    @Test
    public void givenInvalidNegativeVersion_whenValidatingWithNotificationHandler_shouldHaveError() {
        final var actualNumber = -1L;
        final var actualVersion = new Version(actualNumber);
        final var handler = NotificationValidationHandler.create();

        actualVersion.validate(handler);

        assertEquals(1, handler.getErrors().size());
        assertEquals("'version' must be greater than zero", handler.getErrors().get(0).message());
    }

    @Test
    public void givenInvalidZeroVersion_whenValidatingWithNotificationHandler_shouldHaveError() {
        final var actualNumber = 0L;
        final var actualVersion = new Version(actualNumber);
        final var handler = NotificationValidationHandler.create();

        actualVersion.validate(handler);

        assertEquals(1, handler.getErrors().size());
        assertEquals("'version' must be greater than zero", handler.getErrors().get(0).message());
    }

    @Test
    public void givenInvalidNullVersionNumber_whenValidatingWithNotificationHandler_shouldHaveError() {
        final var actualVersion = new Version(null);
        final var handler = NotificationValidationHandler.create();

        actualVersion.validate(handler);

        assertEquals(1, handler.getErrors().size());
        assertEquals("'version' must not be null", handler.getErrors().get(0).message());
    }
}