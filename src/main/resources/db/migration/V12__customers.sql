CREATE TABLE customer_portal_users (
    id UUID PRIMARY KEY,

    business_id UUID NOT NULL
        REFERENCES businesses(id),

    customer_id UUID NOT NULL,

    name VARCHAR(150) NOT NULL,

    email VARCHAR(255) NOT NULL,

    password_hash VARCHAR(255) NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (business_id, customer_id),

    UNIQUE (business_id, email),

    FOREIGN KEY (business_id, customer_id)
        REFERENCES customers(business_id, id),

    CHECK (status IN ('ACTIVE', 'INACTIVE'))
);

CREATE INDEX idx_cpu_business
    ON customer_portal_users(business_id);

ALTER TABLE sales
    ADD CONSTRAINT fk_sales_customer_business
    FOREIGN KEY (business_id, customer_id)
    REFERENCES customers(business_id, id);