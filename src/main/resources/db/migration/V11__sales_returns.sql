CREATE TABLE sales_returns (
    id UUID PRIMARY KEY,
    business_id UUID NOT NULL REFERENCES businesses(id),
    branch_id UUID NOT NULL REFERENCES branches(id),
    sale_id UUID NOT NULL REFERENCES sales(id),
    return_number VARCHAR(50) NOT NULL,
    return_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    reason TEXT,
    created_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (business_id, return_number),
    CHECK (status IN ('DRAFT','SUBMITTED'))
);

CREATE TABLE sales_return_items (
    id UUID PRIMARY KEY,
    sales_return_id UUID NOT NULL REFERENCES sales_returns(id) ON DELETE CASCADE,
    sale_item_id UUID NOT NULL REFERENCES sale_items(id),
    product_id UUID NOT NULL REFERENCES products(id),
    batch_id UUID REFERENCES batches(id),
    quantity NUMERIC(19,3) NOT NULL,
    unit_price NUMERIC(12,2) NOT NULL,
    disposition VARCHAR(20) NOT NULL DEFAULT 'RESTOCK',

    CHECK (quantity > 0),
    CHECK (disposition IN ('RESTOCK','DAMAGED','QUARANTINE'))
);

CREATE INDEX idx_sr_business ON sales_returns(business_id);
CREATE INDEX idx_sr_sale ON sales_returns(sale_id);
CREATE INDEX idx_sri_return ON sales_return_items(sales_return_id);