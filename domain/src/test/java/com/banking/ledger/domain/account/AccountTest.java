package com.banking.ledger.domain.account;

import com.banking.ledger.domain.balance.Balance;
import com.banking.ledger.domain.currency.Currency;
import com.banking.ledger.domain.exceptions.InsufficientFundsException;
import com.banking.ledger.domain.exceptions.NegativeDeltaException;
import com.banking.ledger.domain.exceptions.NotificationException;
import com.banking.ledger.domain.validation.handler.ThrowsValidationHandler;
import com.banking.ledger.domain.version.Version;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class AccountTest {

    @Test
    public void givenValidParams_whenCallNewAccount_thenInstantiateAnAccount() {
        final var expectedFullName = "John Doe";
        final var expectedType = AccountType.MERCHANT;
        final var expectedCurrency = Currency.EUR;
        final var expectedBalance = new Balance(1000L);

        final var actualAccount = Account.newAccount(expectedFullName, expectedType, expectedCurrency, expectedBalance);

        Assertions.assertNotNull(actualAccount);
        Assertions.assertNotNull(actualAccount.getId());
        Assertions.assertEquals(expectedFullName, actualAccount.getFullName());
        Assertions.assertEquals(expectedType, actualAccount.getType());
        Assertions.assertEquals(expectedCurrency, actualAccount.getCurrency());
        Assertions.assertEquals(expectedBalance, actualAccount.getBalance());
        Assertions.assertNotNull(actualAccount.getVersion());
        Assertions.assertEquals(1L, actualAccount.getVersion().number());
    }

    @Test
    public void givenInvalidNullFullName_whenCallNewAccountAndValidate_thenShouldReceiveError() {
        final String expectedFullName = null;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'fullName' should not be null";
        final var expectedType = AccountType.MERCHANT;
        final var expectedCurrency = Currency.EUR;
        final var expectedBalance = new Balance(1000L);

        final var actualException =
                Assertions.assertThrows(
                        NotificationException.class,
                        () -> Account.newAccount(expectedFullName, expectedType, expectedCurrency, expectedBalance)
                );
        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    public void givenInvalidEmptyFullName_whenCallNewAccountAndValidate_thenShouldReceiveError() {
        final var expectedFullName = "";
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'fullName' should not be empty";
        final var expectedType = AccountType.MERCHANT;
        final var expectedCurrency = Currency.EUR;
        final var expectedBalance = new Balance(1000L);

        final var actualException =
                Assertions.assertThrows(
                        NotificationException.class,
                        () -> Account.newAccount(expectedFullName, expectedType, expectedCurrency, expectedBalance)
                );
        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    public void givenInvalidFullNameLengthLessThan4_whenCallNewAccountAndValidate_thenShouldReceiveError() {
        final var expectedFullName = "Joe";
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'fullName' must be between 4 and 255 characters";
        final var expectedType = AccountType.MERCHANT;
        final var expectedCurrency = Currency.EUR;
        final var expectedBalance = new Balance(1000L);

        final var actualException =
                Assertions.assertThrows(
                        NotificationException.class,
                        () -> Account.newAccount(expectedFullName, expectedType, expectedCurrency, expectedBalance)
                );
        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    public void givenInvalidFullNameLengthGreaterThan255_whenCallNewAccountAndValidate_thenShouldReceiveError() {
        final var expectedFullName = """
                Lorem ipsum dolor sit amet, consectetur adipiscing elit. Morbi eget posuere mauris, non feugiat lacus. 
                Proin ac eros lacus. Nam lorem turpis, ultricies id purus in, vehicula scelerisque justo. 
                Curabitur arcu libero, dapibus quis erat vel, suscipit malesuada elit.
                """;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'fullName' must be between 4 and 255 characters";
        final var expectedType = AccountType.MERCHANT;
        final var expectedCurrency = Currency.EUR;
        final var expectedBalance = new Balance(1000L);

        final var actualException =
                Assertions.assertThrows(
                        NotificationException.class,
                        () -> Account.newAccount(expectedFullName, expectedType, expectedCurrency, expectedBalance)
                );
        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    public void givenInvalidFullNameWithoutLastName_whenCallNewAccountAndValidate_thenShouldReceiveError() {
        final var expectedFullName = "John";
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'fullName' must have a last name";
        final var expectedType = AccountType.MERCHANT;
        final var expectedCurrency = Currency.EUR;
        final var expectedBalance = new Balance(1000L);

        final var actualException =
                Assertions.assertThrows(
                        NotificationException.class,
                        () -> Account.newAccount(expectedFullName, expectedType, expectedCurrency, expectedBalance)
                );
        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    public void givenInvalidNullType_whenCallNewAccountAndValidate_thenShouldReceiveError() {
        final var expectedFullName = "John Doe";
        final AccountType expectedType = null;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'type' must not be null";
        final var expectedCurrency = Currency.EUR;
        final var expectedBalance = new Balance(1000L);

        final var actualException =
                Assertions.assertThrows(
                        NotificationException.class,
                        () -> Account.newAccount(expectedFullName, expectedType, expectedCurrency, expectedBalance)
                );
        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    public void givenInvalidNullCurrency_whenCallNewAccountAndValidate_thenShouldReceiveError() {
        final var expectedFullName = "John Doe";
        final var expectedType = AccountType.MERCHANT;
        final Currency expectedCurrency = null;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'currency' must not be null";
        final var expectedBalance = new Balance(1000L);

        final var actualException =
                Assertions.assertThrows(
                        NotificationException.class,
                        () -> Account.newAccount(expectedFullName, expectedType, expectedCurrency, expectedBalance)
                );
        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    public void givenValidPersonalAccountType_whenCallNewAccountAndValidate_thenShouldNotReceiveErrors() {
        final var expectedFullName = "Jane Smith";
        final var expectedType = AccountType.PERSONAL;
        final var expectedCurrency = Currency.EUR;
        final var expectedBalance = new Balance(500L);

        final var actualAccount = Account.newAccount(expectedFullName, expectedType, expectedCurrency, expectedBalance);

        Assertions.assertDoesNotThrow(() -> actualAccount.validate(new ThrowsValidationHandler()));
        Assertions.assertNotNull(actualAccount);
        Assertions.assertNotNull(actualAccount.getId());
        Assertions.assertEquals(expectedFullName, actualAccount.getFullName());
        Assertions.assertEquals(expectedType, actualAccount.getType());
        Assertions.assertEquals(expectedCurrency, actualAccount.getCurrency());
        Assertions.assertEquals(expectedBalance, actualAccount.getBalance());
    }

    @Test
    public void givenValidZeroBalance_whenCallNewAccountAndValidate_thenShouldNotReceiveErrors() {
        final var expectedFullName = "John Doe";
        final var expectedType = AccountType.MERCHANT;
        final var expectedCurrency = Currency.EUR;
        final var expectedBalance = new Balance(0L);

        final var actualAccount = Account.newAccount(expectedFullName, expectedType, expectedCurrency, expectedBalance);

        Assertions.assertDoesNotThrow(() -> actualAccount.validate(new ThrowsValidationHandler()));
        Assertions.assertNotNull(actualAccount);
        Assertions.assertEquals(expectedBalance, actualAccount.getBalance());
        Assertions.assertEquals(0L, actualAccount.getBalance().amount());
    }

    @Test
    public void givenAValidAccount_whenCallCredit_thenReturnAccountWithIncreasedBalance() {
        final var expectedFullName = "John Doe";
        final var expectedType = AccountType.MERCHANT;
        final var expectedCurrency = Currency.EUR;
        final var initialBalance = 1000L;
        final var creditAmount = 500L;
        final var expectedBalance = 1500L;

        final var anAccount = Account.newAccount(
                expectedFullName,
                expectedType,
                expectedCurrency,
                new Balance(initialBalance)
        );

        Assertions.assertDoesNotThrow(() -> anAccount.validate(new ThrowsValidationHandler()));

        final var initialVersion = anAccount.getVersion().number();

        anAccount.credit(creditAmount);

        Assertions.assertNotNull(anAccount);
        Assertions.assertEquals(expectedBalance, anAccount.getBalance().amount());
        Assertions.assertEquals(initialVersion + 1, anAccount.getVersion().number());
    }

    @Test
    public void givenAValidAccount_whenCallDebit_thenReturnAccountWithDecreasedBalance() {
        final var expectedFullName = "John Doe";
        final var expectedType = AccountType.MERCHANT;
        final var expectedCurrency = Currency.EUR;
        final var initialBalance = 1000L;
        final var debitAmount = 300L;
        final var expectedBalance = 700L;

        final var anAccount = Account.newAccount(
                expectedFullName,
                expectedType,
                expectedCurrency,
                new Balance(initialBalance)
        );

        Assertions.assertDoesNotThrow(() -> anAccount.validate(new ThrowsValidationHandler()));

        final var initialVersion = anAccount.getVersion().number();

        anAccount.debit(debitAmount);

        Assertions.assertNotNull(anAccount);
        Assertions.assertEquals(expectedBalance, anAccount.getBalance().amount());
        Assertions.assertEquals(initialVersion + 1, anAccount.getVersion().number());
    }

    @Test
    public void givenAValidAccount_whenCallDebitWithInsufficientFunds_thenShouldThrowException() {
        final var expectedFullName = "John Doe";
        final var expectedType = AccountType.MERCHANT;
        final var expectedCurrency = Currency.EUR;
        final var initialBalance = 500L;
        final var debitAmount = 1000L;

        final var anAccount = Account.newAccount(
                expectedFullName,
                expectedType,
                expectedCurrency,
                new Balance(initialBalance)
        );

        Assertions.assertThrows(
                InsufficientFundsException.class,
                () -> anAccount.debit(debitAmount)
        );
    }

    @Test
    public void givenAValidAccount_whenCallCreditWithNegativeDelta_thenShouldThrowException() {
        final var expectedFullName = "John Doe";
        final var expectedType = AccountType.MERCHANT;
        final var expectedCurrency = Currency.EUR;
        final var initialBalance = 1000L;
        final var negativeDelta = -500L;

        final var anAccount = Account.newAccount(
                expectedFullName,
                expectedType,
                expectedCurrency,
                new Balance(initialBalance)
        );

        Assertions.assertThrows(
                NegativeDeltaException.class,
                () -> anAccount.credit(negativeDelta)
        );
    }

    @Test
    public void givenAValidAccount_whenCallDebitWithNegativeDelta_thenShouldThrowException() {
        final var expectedFullName = "John Doe";
        final var expectedType = AccountType.MERCHANT;
        final var expectedCurrency = Currency.EUR;
        final var initialBalance = 1000L;
        final var negativeDelta = -500L;

        final var anAccount = Account.newAccount(
                expectedFullName,
                expectedType,
                expectedCurrency,
                new Balance(initialBalance)
        );

        Assertions.assertThrows(
                NegativeDeltaException.class,
                () -> anAccount.debit(negativeDelta)
        );
    }

    @Test
    public void givenAValidAccount_whenCallMultipleCredits_thenVersionShouldIncreaseCorrectly() {
        final var expectedFullName = "John Doe";
        final var expectedType = AccountType.MERCHANT;
        final var expectedCurrency = Currency.EUR;
        final var initialBalance = 1000L;

        final var anAccount = Account.newAccount(
                expectedFullName,
                expectedType,
                expectedCurrency,
                new Balance(initialBalance)
        );

        final var initialVersion = anAccount.getVersion().number();

        anAccount.credit(100L);
        anAccount.credit(200L);
        anAccount.credit(300L);

        Assertions.assertEquals(1600L, anAccount.getBalance().amount());
        Assertions.assertEquals(initialVersion + 3, anAccount.getVersion().number());
    }

    @Test
    public void givenAValidAccount_whenCallMultipleDebits_thenVersionShouldIncreaseCorrectly() {
        final var expectedFullName = "John Doe";
        final var expectedType = AccountType.MERCHANT;
        final var expectedCurrency = Currency.EUR;
        final var initialBalance = 1000L;

        final var anAccount = Account.newAccount(
                expectedFullName,
                expectedType,
                expectedCurrency,
                new Balance(initialBalance)
        );

        final var initialVersion = anAccount.getVersion().number();

        anAccount.debit(100L);
        anAccount.debit(200L);
        anAccount.debit(300L);

        Assertions.assertEquals(400L, anAccount.getBalance().amount());
        Assertions.assertEquals(initialVersion + 3, anAccount.getVersion().number());
    }

    @Test
    public void givenAValidAccount_whenCallCreditAndDebit_thenBalanceAndVersionShouldUpdateCorrectly() {
        final var expectedFullName = "John Doe";
        final var expectedType = AccountType.MERCHANT;
        final var expectedCurrency = Currency.EUR;
        final var initialBalance = 1000L;

        final var anAccount = Account.newAccount(
                expectedFullName,
                expectedType,
                expectedCurrency,
                new Balance(initialBalance)
        );

        final var initialVersion = anAccount.getVersion().number();

        anAccount.credit(500L);
        anAccount.debit(300L);

        Assertions.assertEquals(1200L, anAccount.getBalance().amount());
        Assertions.assertEquals(initialVersion + 2, anAccount.getVersion().number());
    }

    @Test
    public void givenValidParams_whenCallWith_thenInstantiateAnAccountWithSpecificId() {
        final var expectedId = AccountId.unique();
        final var expectedFullName = "John Doe";
        final var expectedType = AccountType.MERCHANT;
        final var expectedCurrency = Currency.EUR;
        final var expectedBalance = new Balance(1000L);
        final var expectedVersion = new Version(5L);

        final var actualAccount = Account.with(
                expectedId,
                expectedFullName,
                expectedType,
                expectedCurrency,
                expectedBalance,
                expectedVersion
        );

        Assertions.assertNotNull(actualAccount);
        Assertions.assertEquals(expectedId, actualAccount.getId());
        Assertions.assertEquals(expectedFullName, actualAccount.getFullName());
        Assertions.assertEquals(expectedType, actualAccount.getType());
        Assertions.assertEquals(expectedCurrency, actualAccount.getCurrency());
        Assertions.assertEquals(expectedBalance, actualAccount.getBalance());
        Assertions.assertEquals(expectedVersion, actualAccount.getVersion());
        Assertions.assertEquals(5L, actualAccount.getVersion().number());
    }

    @Test
    public void givenAValidAccount_whenCallDebitExactBalance_thenBalanceShouldBeZero() {
        final var expectedFullName = "John Doe";
        final var expectedType = AccountType.MERCHANT;
        final var expectedCurrency = Currency.EUR;
        final var initialBalance = 1000L;

        final var anAccount = Account.newAccount(
                expectedFullName,
                expectedType,
                expectedCurrency,
                new Balance(initialBalance)
        );

        anAccount.debit(1000L);

        Assertions.assertEquals(0L, anAccount.getBalance().amount());
    }
}
