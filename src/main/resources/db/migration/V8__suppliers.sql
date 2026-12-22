CREATE TABLE suppliers (
    id UUID PRIMARY KEY,
    business_id UUID NOT NULL REFERENCES businesses(id),
    name VARCHAR(200) NOT NULL,
    contact_person VARCHAR(150),
    phone VARCHAR(20),
    email VARCHAR(255),
    address TEXT,
    portal_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (business_id, name)
);

CREATE INDEX idx_suppliers_business ON suppliers(business_id);
CREATE INDEX idx_suppliers_status ON suppliers(business_id, status);

CREATE TABLE stock_transfers (
    id UUID PRIMARY KEY,

    business_id UUID NOT NULL REFERENCES businesses(id),

    request_id UUID NOT NULL,

    source_branch_id UUID NOT NULL,

    destination_branch_id UUID NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'COMPLETED',

    notes VARCHAR(500),

    created_by UUID NOT NULL REFERENCES users(id),

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (business_id, request_id),

    UNIQUE (
        business_id,
        source_branch_id,
        destination_branch_id,
        id
    ),

    FOREIGN KEY (business_id, source_branch_id)
        REFERENCES branches(business_id, id),

    FOREIGN KEY (business_id, destination_branch_id)
        REFERENCES branches(business_id, id),

    CHECK (source_branch_id <> destination_branch_id),

    CHECK (status = 'COMPLETED')
);

CREATE TABLE stock_transfer_items (
    id UUID PRIMARY KEY,

    transfer_id UUID NOT NULL,

    business_id UUID NOT NULL,

    source_branch_id UUID NOT NULL,

    destination_branch_id UUID NOT NULL,

    product_id UUID NOT NULL,

    source_batch_id UUID NOT NULL,

    destination_batch_id UUID NOT NULL,

    quantity NUMERIC(19,3) NOT NULL,

    unit_cost NUMERIC(19,6) NOT NULL,

    outgoing_movement_id UUID NOT NULL UNIQUE
        REFERENCES stock_movements(id),

    incoming_movement_id UUID NOT NULL UNIQUE
        REFERENCES stock_movements(id),

    UNIQUE (transfer_id, source_batch_id),

    FOREIGN KEY (
        business_id,
        source_branch_id,
        destination_branch_id,
        transfer_id
    )
    REFERENCES stock_transfers(
        business_id,
        source_branch_id,
        destination_branch_id,
        id
    ),

    FOREIGN KEY (
        business_id,
        source_branch_id,
        product_id,
        source_batch_id
    )
    REFERENCES batches(
        business_id,
        branch_id,
        product_id,
        id
    ),

    FOREIGN KEY (
        business_id,
        destination_branch_id,
        product_id,
        destination_batch_id
    )
    REFERENCES batches(
        business_id,
        branch_id,
        product_id,
        id
    ),

    CHECK (quantity > 0),

    CHECK (unit_cost >= 0)
);

CREATE INDEX idx_transfers_source
    ON stock_transfers(business_id, source_branch_id);

CREATE INDEX idx_transfers_destination
    ON stock_transfers(business_id, destination_branch_id);

CREATE INDEX idx_transfer_items_transfer
    ON stock_transfer_items(transfer_id);
ALTER TABLE stock_transfers
    ADD COLUMN transfer_number VARCHAR(50);

UPDATE stock_transfers
SET transfer_number = 'ST-' || id::text;

ALTER TABLE stock_transfers
    ALTER COLUMN transfer_number SET NOT NULL;

ALTER TABLE stock_transfers
    ADD CONSTRAINT uq_stock_transfer_number
    UNIQUE (business_id, transfer_number);

CREATE INDEX idx_transfer_source_status_date
    ON stock_transfers(
        business_id,
        source_branch_id,
        status,
        created_at
    );

CREATE INDEX idx_transfer_destination_status_date
    ON stock_transfers(
        business_id,
        destination_branch_id,
        status,
        created_at
    ); 