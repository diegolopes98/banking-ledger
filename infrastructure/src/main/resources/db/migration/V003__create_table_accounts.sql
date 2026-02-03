CREATE TYPE ledger.account_type AS ENUM ('MERCHANT', 'PERSONAL');

CREATE TABLE ledger.accounts (
    id UUID PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    type ledger.account_type NOT NULL,
    currency ledger.currency NOT NULL,
    balance BIGINT NOT NULL,
    version BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_accounts_fullname_currency ON ledger.accounts(full_name, currency);
