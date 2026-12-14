package com.stockpilot.business.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "businesses")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Business {
    @Id private UUID id;
    private String name;
    @Column(unique = true) private String slug;
    @Column(name = "business_type") private String businessType;
    private String status;
    @Column(name = "default_currency") private String defaultCurrency;
    @Column(name = "reporting_currency") private String reportingCurrency;
    @Column(name = "created_at") private Instant createdAt;
}