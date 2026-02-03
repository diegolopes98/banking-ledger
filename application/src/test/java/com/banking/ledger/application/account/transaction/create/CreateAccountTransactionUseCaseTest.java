package com.banking.ledger.application.account.transaction.create;

import com.banking.ledger.application.UseCaseTest;
import com.banking.ledger.application.exception.UseCaseDomainException;
import com.banking.ledger.domain.account.Account;
import com.banking.ledger.domain.account.AccountId;
import com.banking.ledger.domain.account.AccountType;
import com.banking.ledger.domain.account.AccountWriteGateway;
import com.banking.ledger.domain.balance.Balance;
import com.banking.ledger.domain.currency.Currency;
import com.banking.ledger.domain.transaction.Transaction;
import com.banking.ledger.domain.transaction.TransactionWriteGateway;
import com.banking.ledger.domain.version.Version;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CreateAccountTransactionUseCaseTest extends UseCaseTest {

    @InjectMocks
    private CreateAccountTransactionUseCaseImpl useCase;

    @Mock
    private AccountWriteGateway accountGateway;

    @Mock
    private TransactionWriteGateway transactionGateway;

    @Override
    protected List<Object> getMocks() {
        return List.of(accountGateway, transactionGateway);
    }

    @Test
    void givenValidInput_whenExecute_thenShouldCreateTransferSuccessfully() {
        // Given
        final var sourceAccountId = AccountId.unique();
        final var beneficiaryName = "Jane Doe";
        final var amount = 500L;
        final var paymentReference = Optional.of("Payment for services");

        final var sourceAccount = Account.with(
                sourceAccountId,
                "John Doe",
                AccountType.MERCHANT,
                Currency.EUR,
                new Balance(1000L),
                new Version(1L)
        );

        final var destinationAccount = Account.with(
                AccountId.unique(),
                beneficiaryName,
                AccountType.PERSONAL,
                Currency.EUR,
                new Balance(500L),
                new Version(1L)
        );

        final var input = CreateAccountTransactionInput.with(
                sourceAccountId.getValue().toString(),
                beneficiaryName,
                amount,
                paymentReference
        );

        // When
        when(accountGateway.findById(sourceAccountId)).thenReturn(Optional.of(sourceAccount));
        when(accountGateway.findByFullNameAndCurrency(
                beneficiaryName,
                sourceAccount.getCurrency()
        )).thenReturn(Optional.of(destinationAccount));
        when(accountGateway.update(any(Account.class))).thenAnswer(returnsFirstArg());
        when(transactionGateway.create(any(Transaction.class))).thenReturn(null);

        assertDoesNotThrow(() -> useCase.execute(input));

        // Then
        verify(accountGateway, times(1)).findById(sourceAccountId);
        verify(accountGateway, times(1)).findByFullNameAndCurrency(
                beneficiaryName,
                sourceAccount.getCurrency()
        );

        ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionGateway, times(2)).create(transactionCaptor.capture());

        List<Transaction> capturedTransactions = transactionCaptor.getAllValues();
        assertEquals(2, capturedTransactions.size());

        assertEquals(500L, sourceAccount.getBalance().amount());
        assertEquals(2L, sourceAccount.getVersion().number());

        assertEquals(1000L, destinationAccount.getBalance().amount());
        assertEquals(2L, destinationAccount.getVersion().number());

        Transaction debitTx = capturedTransactions.get(0);
        Transaction creditTx = capturedTransactions.get(1);

        assertNotNull(debitTx);
        assertNotNull(creditTx);
        assertEquals(amount, debitTx.getAmount());
        assertEquals(amount, creditTx.getAmount());
        assertEquals(paymentReference, debitTx.getPaymentReference());
        assertEquals(paymentReference, creditTx.getPaymentReference());
    }

    @Test
    void givenNonExistentDestinationAccount_whenExecute_thenShouldThrowNotFoundException() {
        // Given
        final var sourceAccountId = AccountId.unique();
        final var beneficiaryName = "Jane Doe";
        final var amount = 500L;
        final var paymentReference = Optional.of("Payment for services");

        final var sourceAccount = Account.with(
                sourceAccountId,
                "John Doe",
                AccountType.MERCHANT,
                Currency.EUR,
                new Balance(1000L),
                new Version(1L)
        );

        final var input = CreateAccountTransactionInput.with(
                sourceAccountId.getValue().toString(),
                beneficiaryName,
                amount,
                paymentReference
        );

        // When
        when(accountGateway.findById(sourceAccountId)).thenReturn(Optional.of(sourceAccount));
        when(accountGateway.findByFullNameAndCurrency(
                beneficiaryName,
                sourceAccount.getCurrency()
        )).thenReturn(Optional.empty());

        assertThrows(UseCaseDomainException.class, () -> useCase.execute(input));

        // Then
        verify(accountGateway, times(1)).findById(sourceAccountId);
        verify(accountGateway, times(1)).findByFullNameAndCurrency(
                beneficiaryName,
                sourceAccount.getCurrency()
        );
        verify(transactionGateway, never()).create(any());
    }

    @Test
    void givenNonExistentSourceAccount_whenExecute_thenShouldThrowNotFoundException() {
        // Given
        final var sourceAccountId = AccountId.unique();
        final var beneficiaryName = "Jane Doe";
        final var amount = 500L;
        final var paymentReference = Optional.of("Payment for services");

        final var input = CreateAccountTransactionInput.with(
                sourceAccountId.getValue().toString(),
                beneficiaryName,
                amount,
                paymentReference
        );

        // When
        when(accountGateway.findById(sourceAccountId)).thenReturn(Optional.empty());
        assertThrows(UseCaseDomainException.class, () -> useCase.execute(input));

        // Then
        verify(accountGateway, times(1)).findById(sourceAccountId);
        verify(accountGateway, never()).findByFullNameAndCurrency(any(), any());
        verify(transactionGateway, never()).create(any());
    }

    @Test
    void givenRuntimeExceptionFromGateway_whenExecute_thenShouldThrowUseCaseRuntimeException() {
        // Given
        final var sourceAccountId = AccountId.unique();
        final var beneficiaryName = "Jane Doe";
        final var amount = 500L;
        final var paymentReference = Optional.of("Payment for services");

        final var sourceAccount = Account.with(
                sourceAccountId,
                "John Doe",
                AccountType.MERCHANT,
                Currency.EUR,
                new Balance(1000L),
                new Version(1L)
        );

        final var destinationAccount = Account.with(
                AccountId.unique(),
                beneficiaryName,
                AccountType.PERSONAL,
                Currency.EUR,
                new Balance(500L),
                new Version(1L)
        );

        final var input = CreateAccountTransactionInput.with(
                sourceAccountId.getValue().toString(),
                beneficiaryName,
                amount,
                paymentReference
        );

        // When
        when(accountGateway.findById(sourceAccountId)).thenReturn(Optional.of(sourceAccount));
        when(accountGateway.findByFullNameAndCurrency(
                beneficiaryName,
                sourceAccount.getCurrency()
        )).thenReturn(Optional.of(destinationAccount));
        when(accountGateway.update(any(Account.class))).thenAnswer(returnsFirstArg());
        when(transactionGateway.create(any(Transaction.class)))
                .thenThrow(new RuntimeException("Database connection error"));

        // Then
        assertThrows(
                com.banking.ledger.application.exception.UseCaseRuntimeException.class,
                () -> useCase.execute(input)
        );

        verify(accountGateway, times(1)).findById(sourceAccountId);
        verify(accountGateway, times(1)).findByFullNameAndCurrency(
                beneficiaryName,
                sourceAccount.getCurrency()
        );
    }
}
