package com.stockpilot.customerportal.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "customer_portal_users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CustomerPortalUser {
    @Id private UUID id;
    @Column(name = "business_id") private UUID businessId;
    @Column(name = "customer_id") private UUID customerId;
    private String name;
    private String email;
    @Column(name = "password_hash") private String passwordHash;
    private String status;
    @Column(name = "created_at") private Instant createdAt;
}