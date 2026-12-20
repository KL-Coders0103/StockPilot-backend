package com.stockpilot.purchase.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import lombok.*;
import jakarta.persistence.*;

@Entity
@Table(name = "supplier_invoices")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SupplierInvoice {
 @Id private UUID id;
 @Column(name = "business_id") private UUID businessId;
 @Column(name = "supplier_id") private UUID supplierId;
 @Column(name = "purchase_order_id") private UUID purchaseOrderId;
 @Column(name = "invoice_number") private String invoiceNumber;
 @Column(name = "invoice_date") private LocalDate invoiceDate;
 private BigDecimal amount;
 @Column(name = "document_ref") private String documentRef;
 private String status;
 @Column(name = "created_at") private Instant createdAt;
}
