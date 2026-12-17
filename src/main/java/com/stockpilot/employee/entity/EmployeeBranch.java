package com.stockpilot.employee.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "employee_branches")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EmployeeBranch {
    @Id private UUID id;
    @Column(name = "business_id") private UUID businessId;
    @Column(name = "member_id") private UUID memberId;
    @Column(name = "branch_id") private UUID branchId;
    @Column(name = "created_at") private Instant createdAt;
}