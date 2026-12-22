CREATE TABLE purchase_orders (
    id UUID PRIMARY KEY,
    business_id UUID NOT NULL REFERENCES businesses(id),
    branch_id UUID NOT NULL REFERENCES branches(id),
    supplier_id UUID NOT NULL REFERENCES suppliers(id),
    order_number VARCHAR(50) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    order_date DATE,
    expected_delivery DATE,
    notes TEXT,
    acknowledged_at TIMESTAMPTZ,                    
    acknowledged_by UUID REFERENCES users(id),     
    created_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (business_id, order_number),
    CHECK (status IN ('DRAFT','SUBMITTED','PARTIALLY_RECEIVED','COMPLETED','CANCELLED'))
);

CREATE TABLE purchase_order_items (
    id UUID PRIMARY KEY,
    purchase_order_id UUID NOT NULL REFERENCES purchase_orders(id) ON DELETE CASCADE,
    product_id UUID NOT NULL REFERENCES products(id),
    ordered_quantity NUMERIC(19,3) NOT NULL,
    received_quantity NUMERIC(19,3) NOT NULL DEFAULT 0,
    unit_price NUMERIC(12,2) NOT NULL,

    CHECK (ordered_quantity > 0),
    CHECK (received_quantity >= 0),
    CHECK (received_quantity <= ordered_quantity)
);

CREATE TABLE goods_receipts (
    id UUID PRIMARY KEY,
    business_id UUID NOT NULL REFERENCES businesses(id),
    branch_id UUID NOT NULL REFERENCES branches(id),
    purchase_order_id UUID NOT NULL REFERENCES purchase_orders(id),
    receipt_number VARCHAR(50) NOT NULL,
    received_date DATE NOT NULL,
    received_by UUID NOT NULL REFERENCES users(id),
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (business_id, receipt_number)
);

CREATE TABLE goods_receipt_items (
    id UUID PRIMARY KEY,
    goods_receipt_id UUID NOT NULL REFERENCES goods_receipts(id) ON DELETE CASCADE,
    purchase_order_item_id UUID NOT NULL REFERENCES purchase_order_items(id),
    product_id UUID NOT NULL REFERENCES products(id),
    batch_id UUID REFERENCES batches(id),
    received_quantity NUMERIC(19,3) NOT NULL,
    unit_cost NUMERIC(19,6) NOT NULL,

    CHECK (received_quantity > 0)
);

CREATE TABLE supplier_invoices (
    id UUID PRIMARY KEY,
    business_id UUID NOT NULL REFERENCES businesses(id),
    supplier_id UUID NOT NULL REFERENCES suppliers(id),
    purchase_order_id UUID NOT NULL REFERENCES purchase_orders(id),
    invoice_number VARCHAR(100) NOT NULL,
    invoice_date DATE,
    amount NUMERIC(12,2) NOT NULL,
    document_ref TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (business_id, supplier_id, invoice_number),
    CHECK (status IN ('PENDING','APPROVED','REJECTED'))
);

CREATE TABLE purchase_returns (
    id UUID PRIMARY KEY,
    business_id UUID NOT NULL REFERENCES businesses(id),
    branch_id UUID NOT NULL REFERENCES branches(id),
    supplier_id UUID NOT NULL REFERENCES suppliers(id),
    purchase_order_id UUID NOT NULL REFERENCES purchase_orders(id),
    return_number VARCHAR(50) NOT NULL,
    return_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    reason TEXT,
    created_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (business_id, return_number),
    CHECK (status IN ('DRAFT','SUBMITTED'))
);

CREATE TABLE purchase_return_items (
    id UUID PRIMARY KEY,
    purchase_return_id UUID NOT NULL REFERENCES purchase_returns(id) ON DELETE CASCADE,
    product_id UUID NOT NULL REFERENCES products(id),
    batch_id UUID REFERENCES batches(id),
    quantity NUMERIC(19,3) NOT NULL,
    unit_cost NUMERIC(19,6) NOT NULL,

    CHECK (quantity > 0)
);

CREATE TABLE delivery_updates (
    id UUID PRIMARY KEY,
    business_id UUID NOT NULL REFERENCES businesses(id),
    purchase_order_id UUID NOT NULL REFERENCES purchase_orders(id),
    supplier_portal_user_id UUID NOT NULL REFERENCES supplier_portal_users(id),
    message TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_du_po ON delivery_updates(purchase_order_id);
CREATE INDEX idx_po_business ON purchase_orders(business_id);
CREATE INDEX idx_po_supplier ON purchase_orders(supplier_id);
CREATE INDEX idx_po_status ON purchase_orders(business_id, status);
CREATE INDEX idx_gr_business ON goods_receipts(business_id);
CREATE INDEX idx_gr_po ON goods_receipts(purchase_order_id);
CREATE INDEX idx_si_business ON supplier_invoices(business_id);
CREATE INDEX idx_si_po ON supplier_invoices(purchase_order_id);
CREATE INDEX idx_pr_business ON purchase_returns(business_id);
CREATE INDEX idx_pr_po ON purchase_returns(purchase_order_id);