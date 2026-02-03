package com.banking.ledger.domain.transaction;

import com.banking.ledger.domain.account.AccountId;
import com.banking.ledger.domain.exceptions.NotificationException;
import com.banking.ledger.domain.validation.handler.ThrowsValidationHandler;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Optional;

public class TransactionTest {

    @Test
    public void givenValidParams_whenCallNewTransaction_thenInstantiateATransaction() {
        final var expectedAccountId = AccountId.unique();
        final var expectedType = TransactionType.DEBIT;
        final var expectedAmount = 1000L;
        final var expectedPaymentReference = Optional.of("Payment for invoice #123");

        final var actualTransaction = Transaction.newTransaction(
                expectedAccountId,
                expectedType,
                expectedAmount,
                expectedPaymentReference
        );

        Assertions.assertNotNull(actualTransaction);
        Assertions.assertNotNull(actualTransaction.getId());
        Assertions.assertEquals(expectedAccountId, actualTransaction.getAccountId());
        Assertions.assertEquals(expectedType, actualTransaction.getType());
        Assertions.assertEquals(expectedAmount, actualTransaction.getAmount());
        Assertions.assertEquals(expectedPaymentReference, actualTransaction.getPaymentReference());
    }

    @Test
    public void givenValidParamsWithoutPaymentReference_whenCallNewTransaction_thenInstantiateATransaction() {
        final var expectedAccountId = AccountId.unique();
        final var expectedType = TransactionType.CREDIT;
        final var expectedAmount = 500L;
        final var expectedPaymentReference = Optional.<String>empty();

        final var actualTransaction = Transaction.newTransaction(
                expectedAccountId,
                expectedType,
                expectedAmount,
                expectedPaymentReference
        );

        Assertions.assertNotNull(actualTransaction);
        Assertions.assertNotNull(actualTransaction.getId());
        Assertions.assertEquals(expectedAccountId, actualTransaction.getAccountId());
        Assertions.assertEquals(expectedType, actualTransaction.getType());
        Assertions.assertEquals(expectedAmount, actualTransaction.getAmount());
        Assertions.assertTrue(actualTransaction.getPaymentReference().isEmpty());
    }

    @Test
    public void givenInvalidNullType_whenCallNewTransactionAndValidate_thenShouldReceiveError() {
        final var expectedAccountId = AccountId.unique();
        final TransactionType expectedType = null;
        final var expectedAmount = 1000L;
        final var expectedPaymentReference = Optional.of("Payment reference");
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'type' should not be null";

        final var actualException = Assertions.assertThrows(
                NotificationException.class,
                () -> Transaction.newTransaction(expectedAccountId, expectedType, expectedAmount, expectedPaymentReference)
        );

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    public void givenInvalidNullAmount_whenCallNewTransactionAndValidate_thenShouldReceiveError() {
        final var expectedAccountId = AccountId.unique();
        final var expectedType = TransactionType.DEBIT;
        final Long expectedAmount = null;
        final var expectedPaymentReference = Optional.of("Payment reference");
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'amount' should not be null";

        final var actualException = Assertions.assertThrows(
                NotificationException.class,
                () -> Transaction.newTransaction(expectedAccountId, expectedType, expectedAmount, expectedPaymentReference)
        );

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    public void givenInvalidNegativeAmount_whenCallNewTransactionAndValidate_thenShouldReceiveError() {
        final var expectedAccountId = AccountId.unique();
        final var expectedType = TransactionType.DEBIT;
        final var expectedAmount = -100L;
        final var expectedPaymentReference = Optional.of("Payment reference");
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'amount' should not be negative";

        final var actualException = Assertions.assertThrows(
                NotificationException.class,
                () -> Transaction.newTransaction(expectedAccountId, expectedType, expectedAmount, expectedPaymentReference)
        );

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    public void givenInvalidZeroAmount_whenCallNewTransactionAndValidate_thenShouldReceiveError() {
        final var expectedAccountId = AccountId.unique();
        final var expectedType = TransactionType.DEBIT;
        final var expectedAmount = 0L;
        final var expectedPaymentReference = Optional.of("Payment reference");
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'amount' should not be zero";

        final var actualException = Assertions.assertThrows(
                NotificationException.class,
                () -> Transaction.newTransaction(expectedAccountId, expectedType, expectedAmount, expectedPaymentReference)
        );

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    public void givenInvalidPaymentReferenceGreaterThan255_whenCallNewTransactionAndValidate_thenShouldReceiveError() {
        final var expectedAccountId = AccountId.unique();
        final var expectedType = TransactionType.DEBIT;
        final var expectedAmount = 1000L;
        final var expectedPaymentReference = Optional.of("""
                Lorem ipsum dolor sit amet, consectetur adipiscing elit. Morbi eget posuere mauris, non feugiat lacus. 
                Proin ac eros lacus. Nam lorem turpis, ultricies id purus in, vehicula scelerisque justo. 
                Curabitur arcu libero, dapibus quis erat vel, suscipit malesuada elit.
                """);
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'paymentReference' must be between less than 255 characters";

        final var actualException = Assertions.assertThrows(
                NotificationException.class,
                () -> Transaction.newTransaction(expectedAccountId, expectedType, expectedAmount, expectedPaymentReference)
        );

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    public void givenValidPaymentReferenceAt255Characters_whenCallNewTransactionAndValidate_thenShouldNotReceiveErrors() {
        final var expectedAccountId = AccountId.unique();
        final var expectedType = TransactionType.DEBIT;
        final var expectedAmount = 1000L;
        // Create a string with exactly 255 characters
        final var expectedPaymentReference = Optional.of("a".repeat(255));

        final var actualTransaction = Transaction.newTransaction(
                expectedAccountId,
                expectedType,
                expectedAmount,
                expectedPaymentReference
        );

        Assertions.assertDoesNotThrow(() -> actualTransaction.validate(new ThrowsValidationHandler()));
        Assertions.assertNotNull(actualTransaction);
        Assertions.assertEquals(expectedPaymentReference, actualTransaction.getPaymentReference());
    }

    @Test
    public void givenValidCreditTransactionType_whenCallNewTransactionAndValidate_thenShouldNotReceiveErrors() {
        final var expectedAccountId = AccountId.unique();
        final var expectedType = TransactionType.CREDIT;
        final var expectedAmount = 2500L;
        final var expectedPaymentReference = Optional.of("Credit transaction");

        final var actualTransaction = Transaction.newTransaction(
                expectedAccountId,
                expectedType,
                expectedAmount,
                expectedPaymentReference
        );

        Assertions.assertDoesNotThrow(() -> actualTransaction.validate(new ThrowsValidationHandler()));
        Assertions.assertNotNull(actualTransaction);
        Assertions.assertEquals(expectedType, actualTransaction.getType());
    }

    @Test
    public void givenValidDebitTransactionType_whenCallNewTransactionAndValidate_thenShouldNotReceiveErrors() {
        final var expectedAccountId = AccountId.unique();
        final var expectedType = TransactionType.DEBIT;
        final var expectedAmount = 750L;
        final var expectedPaymentReference = Optional.of("Debit transaction");

        final var actualTransaction = Transaction.newTransaction(
                expectedAccountId,
                expectedType,
                expectedAmount,
                expectedPaymentReference
        );

        Assertions.assertDoesNotThrow(() -> actualTransaction.validate(new ThrowsValidationHandler()));
        Assertions.assertNotNull(actualTransaction);
        Assertions.assertEquals(expectedType, actualTransaction.getType());
    }

    @Test
    public void givenValidParams_whenCallWith_thenInstantiateATransactionWithSpecificId() {
        final var expectedId = TransactionId.unique();
        final var expectedAccountId = AccountId.unique();
        final var expectedType = TransactionType.DEBIT;
        final var expectedAmount = 1500L;
        final var expectedPaymentReference = Optional.of("Specific transaction");

        final var actualTransaction = Transaction.with(
                expectedId,
                expectedAccountId,
                expectedType,
                expectedAmount,
                expectedPaymentReference
        );

        Assertions.assertNotNull(actualTransaction);
        Assertions.assertEquals(expectedId, actualTransaction.getId());
        Assertions.assertEquals(expectedAccountId, actualTransaction.getAccountId());
        Assertions.assertEquals(expectedType, actualTransaction.getType());
        Assertions.assertEquals(expectedAmount, actualTransaction.getAmount());
        Assertions.assertEquals(expectedPaymentReference, actualTransaction.getPaymentReference());
    }

    @Test
    public void givenValidMinimalAmount_whenCallNewTransactionAndValidate_thenShouldNotReceiveErrors() {
        final var expectedAccountId = AccountId.unique();
        final var expectedType = TransactionType.DEBIT;
        final var expectedAmount = 1L;
        final var expectedPaymentReference = Optional.<String>empty();

        final var actualTransaction = Transaction.newTransaction(
                expectedAccountId,
                expectedType,
                expectedAmount,
                expectedPaymentReference
        );

        Assertions.assertDoesNotThrow(() -> actualTransaction.validate(new ThrowsValidationHandler()));
        Assertions.assertNotNull(actualTransaction);
        Assertions.assertEquals(expectedAmount, actualTransaction.getAmount());
    }

    @Test
    public void givenValidLargeAmount_whenCallNewTransactionAndValidate_thenShouldNotReceiveErrors() {
        final var expectedAccountId = AccountId.unique();
        final var expectedType = TransactionType.CREDIT;
        final var expectedAmount = 999999999L;
        final var expectedPaymentReference = Optional.of("Large transaction");

        final var actualTransaction = Transaction.newTransaction(
                expectedAccountId,
                expectedType,
                expectedAmount,
                expectedPaymentReference
        );

        Assertions.assertDoesNotThrow(() -> actualTransaction.validate(new ThrowsValidationHandler()));
        Assertions.assertNotNull(actualTransaction);
        Assertions.assertEquals(expectedAmount, actualTransaction.getAmount());
    }

    @Test
    public void givenEmptyPaymentReference_whenCallNewTransactionAndValidate_thenShouldNotReceiveErrors() {
        final var expectedAccountId = AccountId.unique();
        final var expectedType = TransactionType.DEBIT;
        final var expectedAmount = 100L;
        final var expectedPaymentReference = Optional.of("");

        final var actualTransaction = Transaction.newTransaction(
                expectedAccountId,
                expectedType,
                expectedAmount,
                expectedPaymentReference
        );

        Assertions.assertDoesNotThrow(() -> actualTransaction.validate(new ThrowsValidationHandler()));
        Assertions.assertNotNull(actualTransaction);
        Assertions.assertTrue(actualTransaction.getPaymentReference().isPresent());
        Assertions.assertEquals("", actualTransaction.getPaymentReference().get());
    }

    @Test
    public void givenValidShortPaymentReference_whenCallNewTransactionAndValidate_thenShouldNotReceiveErrors() {
        final var expectedAccountId = AccountId.unique();
        final var expectedType = TransactionType.DEBIT;
        final var expectedAmount = 100L;
        final var expectedPaymentReference = Optional.of("Pay");

        final var actualTransaction = Transaction.newTransaction(
                expectedAccountId,
                expectedType,
                expectedAmount,
                expectedPaymentReference
        );

        Assertions.assertDoesNotThrow(() -> actualTransaction.validate(new ThrowsValidationHandler()));
        Assertions.assertNotNull(actualTransaction);
        Assertions.assertEquals(expectedPaymentReference, actualTransaction.getPaymentReference());
    }

    @Test
    public void givenMultipleValidTransactions_whenCreated_thenEachShouldHaveUniqueId() {
        final var accountId = AccountId.unique();
        final var type = TransactionType.DEBIT;
        final var amount = 100L;
        final var paymentReference = Optional.of("Payment");

        final var transaction1 = Transaction.newTransaction(accountId, type, amount, paymentReference);
        final var transaction2 = Transaction.newTransaction(accountId, type, amount, paymentReference);
        final var transaction3 = Transaction.newTransaction(accountId, type, amount, paymentReference);

        Assertions.assertNotEquals(transaction1.getId(), transaction2.getId());
        Assertions.assertNotEquals(transaction1.getId(), transaction3.getId());
        Assertions.assertNotEquals(transaction2.getId(), transaction3.getId());
    }
}
