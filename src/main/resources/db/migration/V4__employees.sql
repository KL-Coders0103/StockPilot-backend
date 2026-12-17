CREATE TABLE employee_branches (
    id UUID PRIMARY KEY,
    business_id UUID NOT NULL REFERENCES businesses(id),
    member_id UUID NOT NULL REFERENCES business_members(id),
    branch_id UUID NOT NULL REFERENCES branches(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (business_id, member_id, branch_id)
);

CREATE INDEX idx_emp_branches_member ON employee_branches(member_id);
CREATE INDEX idx_emp_branches_branch ON employee_branches(branch_id);