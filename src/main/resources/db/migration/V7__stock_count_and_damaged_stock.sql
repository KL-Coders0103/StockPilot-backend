CREATE TABLE stock_counts (
    id UUID PRIMARY KEY,

    business_id UUID NOT NULL REFERENCES businesses(id),

    branch_id UUID NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',

    notes VARCHAR(500),

    created_by UUID NOT NULL REFERENCES users(id),

    reconciled_by UUID REFERENCES users(id),

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    submitted_at TIMESTAMPTZ,

    reconciled_at TIMESTAMPTZ,

    UNIQUE (business_id, branch_id, id),

    FOREIGN KEY (business_id, branch_id)
        REFERENCES branches(business_id, id),

    CHECK (status IN (
        'DRAFT',
        'SUBMITTED',
        'RECONCILED',
        'CANCELLED'
    ))
);

CREATE TABLE stock_count_items (
    id UUID PRIMARY KEY,

    count_id UUID NOT NULL,

    business_id UUID NOT NULL,

    branch_id UUID NOT NULL,

    product_id UUID NOT NULL,

    batch_id UUID NOT NULL,

    system_quantity NUMERIC(19,3) NOT NULL,

    counted_quantity NUMERIC(19,3),

    adjustment_cost NUMERIC(19,6),

    snapshot_updated_at TIMESTAMPTZ NOT NULL,

    UNIQUE (count_id, batch_id),

    FOREIGN KEY (business_id, branch_id, count_id)
        REFERENCES stock_counts(business_id, branch_id, id),

    FOREIGN KEY (business_id, branch_id, product_id, batch_id)
        REFERENCES batches(business_id, branch_id, product_id, id),

    CHECK (system_quantity >= 0),

    CHECK (counted_quantity >= 0),

    CHECK (adjustment_cost >= 0)
);

CREATE TABLE damaged_stock (
    id UUID PRIMARY KEY,

    business_id UUID NOT NULL REFERENCES businesses(id),

    branch_id UUID NOT NULL,

    product_id UUID NOT NULL,

    batch_id UUID NOT NULL,

    request_id UUID NOT NULL,

    movement_id UUID NOT NULL UNIQUE
        REFERENCES stock_movements(id),

    quantity NUMERIC(19,3) NOT NULL,

    unit_cost NUMERIC(19,6) NOT NULL,

    loss_amount NUMERIC(38,9) NOT NULL,

    reason VARCHAR(250) NOT NULL,

    recorded_by UUID NOT NULL REFERENCES users(id),

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (business_id, branch_id, request_id),

    FOREIGN KEY (business_id, branch_id, product_id, batch_id)
        REFERENCES batches(business_id, branch_id, product_id, id),

    CHECK (quantity > 0),

    CHECK (unit_cost >= 0),

    CHECK (loss_amount >= 0)
);

CREATE INDEX idx_stock_counts_business_branch
    ON stock_counts(business_id, branch_id);

CREATE INDEX idx_stock_counts_status
    ON stock_counts(business_id, status);

CREATE INDEX idx_count_items_count
    ON stock_count_items(count_id);

CREATE INDEX idx_damaged_stock_business_branch
    ON damaged_stock(business_id, branch_id);

CREATE INDEX idx_damaged_stock_product
    ON damaged_stock(business_id, product_id);
    
    ALTER TABLE stock_counts
    ADD COLUMN count_number VARCHAR(50);

UPDATE stock_counts
SET count_number = 'SC-' || id::text;

ALTER TABLE stock_counts
    ALTER COLUMN count_number SET NOT NULL;

ALTER TABLE stock_counts
    ADD CONSTRAINT uq_stock_count_number
    UNIQUE (business_id, branch_id, count_number);

CREATE INDEX idx_stock_count_branch_status_date
    ON stock_counts(
        business_id,
        branch_id,
        status,
        created_at
    );