CREATE TABLE customers (
    id UUID PRIMARY KEY,

    business_id UUID NOT NULL
        REFERENCES businesses(id),

    name VARCHAR(150) NOT NULL,

    phone VARCHAR(20),

    email VARCHAR(255),

    address TEXT,

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (business_id, id),

    CHECK (status IN ('ACTIVE', 'INACTIVE')),

    CHECK (LENGTH(TRIM(name)) > 0)
);

CREATE INDEX idx_customers_business_name
    ON customers(business_id, name);

CREATE INDEX idx_customers_business_phone
    ON customers(business_id, phone);

CREATE INDEX idx_customers_business_status
    ON customers(business_id, status);

ALTER TABLE sales
    ADD CONSTRAINT fk_sales_business_customer
    FOREIGN KEY (business_id, customer_id)
    REFERENCES customers(business_id, id);