package com.stockpilot.branch.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "branches")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Branch {
    @Id private UUID id;
    @Column(name = "business_id") private UUID businessId;
    private String name;
    private String code;
    private String address;
    private String phone;
    private String status;
    @Column(name = "created_at") private Instant createdAt;
    @Column(name = "updated_at") private Instant updatedAt;
}