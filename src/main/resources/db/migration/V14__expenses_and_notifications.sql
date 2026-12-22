CREATE TABLE expenses (
    id UUID PRIMARY KEY,

    business_id UUID NOT NULL REFERENCES businesses(id),

    branch_id UUID NOT NULL,

    category VARCHAR(100) NOT NULL,

    description VARCHAR(500),

    amount NUMERIC(14,2) NOT NULL,

    expense_date DATE NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    created_by UUID NOT NULL REFERENCES users(id),

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    FOREIGN KEY (business_id, branch_id)
        REFERENCES branches(business_id, id),

    CHECK (amount > 0),

    CHECK (status IN ('ACTIVE', 'VOID'))
);

CREATE INDEX idx_expenses_business_branch
    ON expenses(business_id, branch_id);

CREATE INDEX idx_expenses_date
    ON expenses(business_id, expense_date);

CREATE INDEX idx_expenses_category
    ON expenses(business_id, category);
    
    
    
    CREATE TABLE notifications (
    id UUID PRIMARY KEY,

    business_id UUID NOT NULL REFERENCES businesses(id),

    user_id UUID NOT NULL REFERENCES users(id),

    branch_id UUID NOT NULL,

    source_id UUID NOT NULL,

    type VARCHAR(30) NOT NULL,

    title VARCHAR(150) NOT NULL,

    message VARCHAR(500) NOT NULL,

    is_read BOOLEAN NOT NULL DEFAULT FALSE,

    active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    read_at TIMESTAMPTZ,

    FOREIGN KEY (business_id, branch_id)
        REFERENCES branches(business_id, id),

    UNIQUE (
        business_id,
        user_id,
        branch_id,
        type,
        source_id
    ),

    CHECK (type IN (
        'LOW_STOCK',
        'EXPIRING_BATCH',
        'EXPIRED_BATCH'
    ))
);

CREATE TABLE notification_preferences (
    id UUID PRIMARY KEY,

    business_id UUID NOT NULL REFERENCES businesses(id),

    user_id UUID NOT NULL REFERENCES users(id),

    low_stock_enabled BOOLEAN NOT NULL DEFAULT TRUE,

    expiry_enabled BOOLEAN NOT NULL DEFAULT TRUE,

    low_stock_threshold NUMERIC(19,3)
        NOT NULL DEFAULT 10,

    expiry_days INTEGER NOT NULL DEFAULT 30,

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (business_id, user_id),

    CHECK (low_stock_threshold >= 0),

    CHECK (expiry_days BETWEEN 0 AND 365)
);

CREATE INDEX idx_notifications_user
    ON notifications(business_id, user_id, branch_id);

CREATE INDEX idx_notifications_read
    ON notifications(business_id, user_id, is_read);

CREATE INDEX idx_notifications_active
    ON notifications(business_id, user_id, active);