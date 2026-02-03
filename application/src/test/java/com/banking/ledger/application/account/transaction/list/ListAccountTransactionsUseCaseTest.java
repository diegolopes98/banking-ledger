package com.banking.ledger.application.account.transaction.list;

import com.banking.ledger.application.UseCaseTest;
import com.banking.ledger.domain.account.Account;
import com.banking.ledger.domain.account.AccountId;
import com.banking.ledger.domain.account.AccountReadGateway;
import com.banking.ledger.domain.account.AccountType;
import com.banking.ledger.domain.balance.Balance;
import com.banking.ledger.domain.currency.Currency;
import com.banking.ledger.domain.pagination.Direction;
import com.banking.ledger.domain.pagination.Pagination;
import com.banking.ledger.domain.pagination.Query;
import com.banking.ledger.domain.transaction.Transaction;
import com.banking.ledger.domain.transaction.TransactionReadGateway;
import com.banking.ledger.domain.transaction.TransactionType;
import com.banking.ledger.domain.version.Version;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ListAccountTransactionsUseCaseTest extends UseCaseTest {

    @InjectMocks
    private ListAccountTransactionsUseCaseImpl useCase;

    @Mock
    private AccountReadGateway accountReadGateway;

    @Mock
    private TransactionReadGateway transactionReadGateway;


    @Override
    protected List<Object> getMocks() {
        return List.of(
                accountReadGateway,
                transactionReadGateway
        );
    }

    @Test
    void givenValidInput_whenExecute_thenShouldReturnPaginatedTransactions() {
        // Given
        final var accountId = AccountId.unique();
        final var query = new Query(0, 10, Direction.DESC);
        final var input = ListAccountTransactionsInput.with(
                accountId.getValue().toString(),
                query.page(),
                query.perPage(),
                query.direction().name()
        );

        final var account = Account.with(
                accountId,
                "Jane Doe",
                AccountType.MERCHANT,
                Currency.USD,
                new Balance(0L),
                new Version(1L)
        );

        final var transaction = Transaction.newTransaction(
                accountId,
                TransactionType.CREDIT,
                100L,
                Optional.of("Test payment")
        );

        final var expectedPagination = new Pagination<>(0, 10, 1, List.of(transaction));

        when(accountReadGateway.findById(accountId)).thenReturn(Optional.of(account));
        when(transactionReadGateway.findAllByAccountId(accountId, query)).thenReturn(expectedPagination);

        // When
        final var result = useCase.execute(input);

        // Then
        assertNotNull(result);
        assertEquals(1, result.pagination().total());
        assertEquals(1, result.pagination().items().size());

        verify(transactionReadGateway, times(1)).findAllByAccountId(accountId, query);
    }

    @Test
    void givenNonExistentAccount_whenExecute_thenShouldThrowNotFoundException() {
        // Given
        final var accountId = AccountId.unique();
        final var query = new Query(0, 10, Direction.DESC);
        final var input = ListAccountTransactionsInput.with(
                accountId.getValue().toString(),
                query.page(),
                query.perPage(),
                query.direction().name()
        );

        when(accountReadGateway.findById(accountId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(
                com.banking.ledger.application.exception.UseCaseDomainException.class,
                () -> useCase.execute(input)
        );

        verify(accountReadGateway, times(1)).findById(accountId);
        verify(transactionReadGateway, never()).findAllByAccountId(any(), any());
    }

    @Test
    void givenRuntimeExceptionFromGateway_whenExecute_thenShouldThrowUseCaseRuntimeException() {
        // Given
        final var accountId = AccountId.unique();
        final var query = new Query(0, 10, Direction.DESC);
        final var input = ListAccountTransactionsInput.with(
                accountId.getValue().toString(),
                query.page(),
                query.perPage(),
                query.direction().name()
        );

        final var account = Account.with(
                accountId,
                "Jane Doe",
                AccountType.MERCHANT,
                Currency.USD,
                new Balance(0L),
                new Version(1L)
        );

        when(accountReadGateway.findById(accountId)).thenReturn(Optional.of(account));
        when(transactionReadGateway.findAllByAccountId(accountId, query))
                .thenThrow(new RuntimeException("Database connection error"));

        // When & Then
        assertThrows(
                com.banking.ledger.application.exception.UseCaseRuntimeException.class,
                () -> useCase.execute(input)
        );

        verify(accountReadGateway, times(1)).findById(accountId);
        verify(transactionReadGateway, times(1)).findAllByAccountId(accountId, query);
    }
}
