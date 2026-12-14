package com.stockpilot.business.entity;

import com.stockpilot.common.security.Role;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "business_members")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BusinessMember {
    @Id private UUID id;
    @Column(name = "business_id") private UUID businessId;
    @Column(name = "user_id") private UUID userId;
    @Enumerated(EnumType.STRING) private Role role;
    private String status;
    @Column(name = "created_at") private Instant createdAt;
}