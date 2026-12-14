package com.stockpilot.supplierportal.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "supplier_portal_users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SupplierPortalUser {
    @Id private UUID id;
    @Column(name = "business_id") private UUID businessId;
    @Column(name = "supplier_id") private UUID supplierId;
    private String name;
    private String email;
    @Column(name = "password_hash") private String passwordHash;
    private String status;
    @Column(name = "created_at") private Instant createdAt;
}