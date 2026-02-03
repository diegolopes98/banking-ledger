package com.banking.ledger.domain.balance;

import com.banking.ledger.domain.validation.handler.NotificationValidationHandler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BalanceTest {

    @Test
    public void givenZeroBalance_whenCreditingPositiveAmount_shouldReturnBalancePlusDelta() {
        final var actualAmount = 0L;
        final var actualDelta = 1L;
        final var actualBalance = new Balance(actualAmount);

        final var expectedAmount = actualAmount + actualDelta;

        assertEquals(expectedAmount, actualBalance.credit(actualDelta).amount());
    }

    @Test
    public void givenZeroBalance_whenCreditingNegativeAmount_shouldReturnBalancePlusDelta() {
        final var actualAmount = 0L;
        final var actualDelta = -1L;
        final var actualBalance = new Balance(actualAmount);

        final var expectedAmount = actualAmount + actualDelta;

        assertEquals(expectedAmount, actualBalance.credit(actualDelta).amount());
    }

    @Test
    public void givenZeroBalance_whenDebitingPositiveAmount_shouldReturnBalanceMinusDelta() {
        final var actualAmount = 0L;
        final var actualDelta = 1L;
        final var actualBalance = new Balance(actualAmount);

        final var expectedAmount = actualAmount - actualDelta;

        assertEquals(expectedAmount, actualBalance.debit(actualDelta).amount());
    }

    @Test
    public void givenZeroBalance_whenDebitingNegativeAmount_shouldReturnBalanceMinusDelta() {
        final var actualAmount = 0L;
        final var actualDelta = -1L;
        final var actualBalance = new Balance(actualAmount);

        final var expectedAmount = actualAmount - actualDelta;

        assertEquals(expectedAmount, actualBalance.debit(actualDelta).amount());
    }

    @Test
    public void givenValidBalance_whenValidatingWithNotificationHandler_shouldNotHaveErrors() {
        final var actualAmount = 100L;
        final var actualBalance = new Balance(actualAmount);
        final var handler = NotificationValidationHandler.create();

        actualBalance.validate(handler);

        assertTrue(handler.getErrors().isEmpty());
    }

    @Test
    public void givenInvalidNegativeBalance_whenValidatingWithNotificationHandler_shouldHaveError() {
        final var actualAmount = -1L;
        final var actualBalance = new Balance(actualAmount);
        final var handler = NotificationValidationHandler.create();

        actualBalance.validate(handler);

        assertEquals(1, handler.getErrors().size());
        assertEquals("'balance' must be positive", handler.getErrors().get(0).message());
    }

    @Test
    public void givenInvalidNullBalanceAmount_whenValidatingWithNotificationHandler_shouldHaveError() {
        final var actualBalance = new Balance(null);
        final var handler = NotificationValidationHandler.create();

        actualBalance.validate(handler);

        assertEquals(1, handler.getErrors().size());
        assertEquals("'balance' must not be null", handler.getErrors().get(0).message());
    }
}