CREATE TABLE customers (
    id UUID PRIMARY KEY,

    business_id UUID NOT NULL
        REFERENCES businesses(id),

    name VARCHAR(150) NOT NULL,

    phone VARCHAR(20),

    email VARCHAR(255),

    address TEXT,

    portal_enabled BOOLEAN NOT NULL DEFAULT FALSE,

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (business_id, id),

    CHECK (status IN ('ACTIVE', 'INACTIVE'))
);

CREATE INDEX idx_customers_business
    ON customers(business_id);

CREATE INDEX idx_customers_phone
    ON customers(business_id, phone);

CREATE INDEX idx_customers_status
    ON customers(business_id, status);

CREATE INDEX idx_customers_email
    ON customers(business_id, email);