CREATE TABLE supplier_notifications (
    id UUID PRIMARY KEY,
    business_id UUID NOT NULL REFERENCES businesses(id),
    supplier_portal_user_id UUID NOT NULL REFERENCES supplier_portal_users(id),
    purchase_order_id UUID REFERENCES purchase_orders(id),
    type VARCHAR(30) NOT NULL,
    title VARCHAR(150) NOT NULL,
    message VARCHAR(500) NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    read_at TIMESTAMPTZ,

    CHECK (type IN ('PURCHASE_ORDER_ASSIGNED', 'PURCHASE_ORDER_CANCELLED'))
);

CREATE INDEX idx_sn_supplier ON supplier_notifications(business_id, supplier_portal_user_id);
CREATE INDEX idx_sn_read ON supplier_notifications(business_id, supplier_portal_user_id, is_read);