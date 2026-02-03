package com.banking.ledger.application.account.transaction.create;

import com.banking.ledger.application.exception.UseCaseDomainException;
import com.banking.ledger.application.exception.UseCaseRuntimeException;
import com.banking.ledger.application.metadata.Metadata;
import com.banking.ledger.domain.account.Account;
import com.banking.ledger.domain.account.AccountWriteGateway;
import com.banking.ledger.domain.exceptions.DomainException;
import com.banking.ledger.domain.exceptions.NotFoundException;
import com.banking.ledger.domain.transaction.Transaction;
import com.banking.ledger.domain.transaction.TransactionType;
import com.banking.ledger.domain.transaction.TransactionWriteGateway;

import java.util.Objects;

public class CreateAccountTransactionUseCaseImpl implements CreateAccountTransactionUseCase {

    private final AccountWriteGateway accountGateway;
    private final TransactionWriteGateway transactionGateway;

    public CreateAccountTransactionUseCaseImpl(final AccountWriteGateway accountGateway, final TransactionWriteGateway transactionGateway) {
        this.accountGateway = Objects.requireNonNull(accountGateway);
        this.transactionGateway = Objects.requireNonNull(transactionGateway);
    }

    @Override
    public Metadata execute(CreateAccountTransactionInput input) {
        final var md = Metadata.empty();

        md.add("account.source.id", input.sourceAccountId().getValue().toString());

        md.add("account.destination.beneficiaryName", input.beneficiaryName());

        md.add("transaction.destination.amount", input.amount());
        md.add("transaction.source.amount", input.amount());

        try {
            final var source = accountGateway.findById(input.sourceAccountId())
                    .orElseThrow(() -> NotFoundException.with(Account.class));

            md.add("account.destination.currency", source.getCurrency().name());
            md.add("account.source.currency", source.getCurrency().name());

            final var destination = accountGateway.findByFullNameAndCurrency(
                            input.beneficiaryName(),
                            source.getCurrency()
                    )
                    .orElseThrow(() -> NotFoundException.with(Account.class));

            md.add("account.destination.id", destination.getId().getValue().toString());

            source.debit(input.amount());
            destination.credit(input.amount());

            accountGateway.update(source);
            accountGateway.update(destination);

            final var sourceDebitTx = Transaction.newTransaction(
                    source.getId(),
                    TransactionType.DEBIT,
                    input.amount(),
                    input.paymentReference()
            );

            final var destinationCreditTx = Transaction.newTransaction(
                    destination.getId(),
                    TransactionType.CREDIT,
                    input.amount(),
                    input.paymentReference()
            );

            md.add("transaction.source.id", sourceDebitTx.getId().getValue().toString());
            md.add("transaction.destination.id", destinationCreditTx.getId().getValue().toString());

            transactionGateway.create(sourceDebitTx);
            transactionGateway.create(destinationCreditTx);

            return md;
        } catch (DomainException e) {
            throw new UseCaseDomainException(e, md);
        } catch (RuntimeException e) {
            throw new UseCaseRuntimeException(e, md);
        }
    }
}
