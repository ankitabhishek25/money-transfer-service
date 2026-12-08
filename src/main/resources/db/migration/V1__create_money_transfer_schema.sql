CREATE TABLE users (
    id UUID PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    email VARCHAR(320) NOT NULL UNIQUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE accounts (
    id VARCHAR(40) PRIMARY KEY,
    user_id UUID NOT NULL,
    currency VARCHAR(3) NOT NULL,
    balance NUMERIC(19, 2) NOT NULL,
    business_timezone VARCHAR(64) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_accounts_users FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT chk_accounts_balance_nonnegative CHECK (balance >= 0)
);

CREATE INDEX idx_accounts_user_id ON accounts(user_id);

CREATE TABLE transfers (
    id VARCHAR(40) PRIMARY KEY,
    source_account_id VARCHAR(40) NOT NULL,
    destination_account_id VARCHAR(40) NOT NULL,
    source_amount NUMERIC(19, 2) NOT NULL,
    source_currency VARCHAR(3) NOT NULL,
    destination_amount NUMERIC(19, 2) NOT NULL,
    destination_currency VARCHAR(3) NOT NULL,
    exchange_rate NUMERIC(19, 8),
    status VARCHAR(20) NOT NULL,
    idempotency_key VARCHAR(100),
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_transfers_source_account FOREIGN KEY (source_account_id) REFERENCES accounts(id),
    CONSTRAINT fk_transfers_destination_account FOREIGN KEY (destination_account_id) REFERENCES accounts(id),
    CONSTRAINT chk_transfers_source_amount_positive CHECK (source_amount > 0),
    CONSTRAINT chk_transfers_destination_amount_positive CHECK (destination_amount > 0),
    CONSTRAINT chk_transfers_accounts_different CHECK (source_account_id <> destination_account_id),
    CONSTRAINT uq_transfers_idempotency_key UNIQUE (idempotency_key)
);

CREATE INDEX idx_transfers_source_account_created
    ON transfers(source_account_id, created_at)
    WHERE status = 'COMPLETED';
CREATE INDEX idx_transfers_destination_account ON transfers(destination_account_id);
