package com.stockpilot.supplier.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "suppliers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Supplier {

    @Id private UUID id;
    @Column(name = "business_id", nullable = false) private UUID businessId;
    private String name;
    @Column(name = "contact_person") private String contactPerson;
    private String phone;
    private String email;
    private String address;
    @Column(name = "portal_enabled") private Boolean portalEnabled;
    private String status;
    @Column(name = "created_at") private Instant createdAt;
    @Column(name = "updated_at") private Instant updatedAt;
}