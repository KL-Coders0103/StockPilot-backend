ALTER TABLE branches
    ADD CONSTRAINT uq_v6_branch_business
    UNIQUE (business_id, id);

ALTER TABLE products
    ADD CONSTRAINT uq_v6_product_business
    UNIQUE (business_id, id);

CREATE TABLE batches (
    id UUID PRIMARY KEY,
    business_id UUID NOT NULL REFERENCES businesses(id),
    branch_id UUID NOT NULL,
    product_id UUID NOT NULL,
    batch_number VARCHAR(100) NOT NULL,
    manufacturing_date DATE,
    expiry_date DATE,
    quantity NUMERIC(19,3) NOT NULL DEFAULT 0,
    reserved_quantity NUMERIC(19,3) NOT NULL DEFAULT 0,
    unit_cost NUMERIC(19,6) NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (business_id, branch_id, product_id, batch_number),
    UNIQUE (business_id, branch_id, product_id, id),

    FOREIGN KEY (business_id, branch_id)
        REFERENCES branches(business_id, id),

    FOREIGN KEY (business_id, product_id)
        REFERENCES products(business_id, id),

    CHECK (quantity >= 0),
    CHECK (reserved_quantity >= 0),
    CHECK (reserved_quantity <= quantity),
    CHECK (unit_cost >= 0),
    CHECK (status IN ('ACTIVE', 'QUARANTINED')),
    CHECK (
        manufacturing_date IS NULL
        OR expiry_date IS NULL
        OR expiry_date >= manufacturing_date
    )
);

CREATE INDEX idx_batches_fefo
    ON batches (
        business_id, branch_id, product_id,
        expiry_date, created_at, id
    );

CREATE TABLE stock_movements (
    id UUID PRIMARY KEY,
    business_id UUID NOT NULL REFERENCES businesses(id),
    branch_id UUID NOT NULL,
    product_id UUID NOT NULL,
    batch_id UUID NOT NULL,
    movement_type VARCHAR(30) NOT NULL,
    quantity_change NUMERIC(19,3) NOT NULL,
    quantity_after NUMERIC(19,3) NOT NULL,
    unit_cost NUMERIC(19,6) NOT NULL,
    reason VARCHAR(250) NOT NULL,
    created_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    FOREIGN KEY (business_id, branch_id, product_id, batch_id)
        REFERENCES batches(business_id, branch_id, product_id, id),

    CHECK (quantity_after >= 0),
    CHECK (quantity_change <> 0),
    CHECK (movement_type IN (
        'STOCK_IN', 'STOCK_OUT', 'ADJUSTMENT'
    ))
);

CREATE INDEX idx_movements_business_branch
    ON stock_movements (
        business_id, branch_id, created_at DESC
    );

CREATE TABLE inventory_commands (
    business_id UUID NOT NULL,
    branch_id UUID NOT NULL,
    request_id UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    PRIMARY KEY (business_id, branch_id, request_id),

    FOREIGN KEY (business_id, branch_id)
        REFERENCES branches(business_id, id)
);

CREATE VIEW inventory AS
SELECT
    business_id,
    branch_id,
    product_id,
    SUM(quantity) AS quantity_on_hand,
    SUM(reserved_quantity) AS reserved_quantity,
    SUM(quantity - reserved_quantity) AS available_quantity,

    SUM(
        CASE
            WHEN status = 'ACTIVE'
            AND (
                expiry_date IS NULL
                OR expiry_date >=
                    (CURRENT_TIMESTAMP AT TIME ZONE 'UTC')::date
            )
            THEN quantity - reserved_quantity
            ELSE 0
        END
    ) AS sellable_quantity,

    SUM(quantity * unit_cost) AS inventory_value,

    CASE
        WHEN SUM(quantity) = 0 THEN 0
        ELSE ROUND(
            SUM(quantity * unit_cost) / SUM(quantity), 6
        )
    END AS average_cost

FROM batches
GROUP BY business_id, branch_id, product_id;

CREATE FUNCTION v6_protect_stock_movements()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    RAISE EXCEPTION 'Stock movement history is immutable';
END;
$$;

CREATE TRIGGER trg_v6_immutable_movements
BEFORE UPDATE OR DELETE ON stock_movements
FOR EACH ROW
EXECUTE FUNCTION v6_protect_stock_movements();