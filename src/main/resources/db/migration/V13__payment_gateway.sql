CREATE TABLE payment_gateway_configs (
    id UUID PRIMARY KEY,
    business_id UUID NOT NULL REFERENCES businesses(id),
    provider VARCHAR(30) NOT NULL DEFAULT 'RAZORPAY',
    api_key_ref VARCHAR(255) NOT NULL,
    webhook_secret_ref VARCHAR(255) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (business_id, provider),
    CHECK (provider = 'RAZORPAY')
);

CREATE TABLE payment_transactions (
    id UUID PRIMARY KEY,
    business_id UUID NOT NULL REFERENCES businesses(id),
    sale_id UUID REFERENCES sales(id),
    provider VARCHAR(30) NOT NULL DEFAULT 'RAZORPAY',
    provider_txn_id VARCHAR(255),
    amount NUMERIC(12,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'CREATED',
    idempotency_key VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (idempotency_key),
    CHECK (status IN ('CREATED','PENDING','PAID','FAILED','REFUNDED')),
    CHECK (amount > 0),
    CHECK (provider = 'RAZORPAY')
);

CREATE TABLE payment_webhook_events (
    id UUID PRIMARY KEY,
    business_id UUID NOT NULL REFERENCES businesses(id),
    provider VARCHAR(30) NOT NULL DEFAULT 'RAZORPAY',
    provider_event_id VARCHAR(255) NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    payload TEXT NOT NULL,
    processed BOOLEAN NOT NULL DEFAULT FALSE,
    received_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (provider, provider_event_id),
    CHECK (provider = 'RAZORPAY')
);

CREATE INDEX idx_pg_config_business ON payment_gateway_configs(business_id);
CREATE INDEX idx_pt_business ON payment_transactions(business_id);
CREATE INDEX idx_pt_sale ON payment_transactions(sale_id);
CREATE INDEX idx_pt_status ON payment_transactions(business_id, status);
CREATE INDEX idx_pwe_business ON payment_webhook_events(business_id);