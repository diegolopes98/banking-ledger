CREATE TYPE ledger.transaction_type AS ENUM ('DEBIT', 'CREDIT');

CREATE TABLE ledger.transactions (
    id UUID PRIMARY KEY,
    account_id UUID NOT NULL,
    type ledger.transaction_type NOT NULL,
    amount BIGINT NOT NULL,
    payment_reference VARCHAR(255),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_transactions_account FOREIGN KEY (account_id) REFERENCES ledger.accounts(id)
);

CREATE INDEX idx_transactions_account_created ON ledger.transactions(account_id, created_at DESC);
