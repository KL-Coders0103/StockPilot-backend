package com.stockpilot.salesreturns.entity;
 
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.*;
@Entity
@Table(name = "sales_returns")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SalesReturn {
 @Id private UUID id;
 @Column(name = "business_id") private UUID businessId;
 @Column(name = "branch_id") private UUID branchId;
 @Column(name = "sale_id") private UUID saleId;
 @Column(name = "return_number") private String returnNumber;
 @Column(name = "return_date") private LocalDate returnDate;
 private String status;
 private String reason;
 @Column(name = "created_by") private UUID createdBy;
 @Column(name = "created_at") private Instant createdAt;
 @Column(name = "updated_at") private Instant updatedAt;
}