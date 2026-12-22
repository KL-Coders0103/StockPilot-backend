package com.stockpilot.sales.service;

import com.stockpilot.audit.annotation.Auditable;
import com.stockpilot.common.exception.AppException;
import com.stockpilot.common.security.TenantContext;
import com.stockpilot.inventory.dto.StockOutRequest;
import com.stockpilot.inventory.entity.Inventory;
import com.stockpilot.inventory.repository.InventoryRepository;
import com.stockpilot.inventory.service.InventoryService;
import com.stockpilot.sales.dto.*;
import com.stockpilot.sales.entity.*;
import com.stockpilot.sales.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.stockpilot.customer.entity.Customer;
import com.stockpilot.customer.repository.CustomerRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SalesService {

    private final SaleRepository saleRepo;
    private final SaleItemRepository saleItemRepo;
    private final PaymentRepository paymentRepo;
    private final InventoryRepository inventoryRepository;
    private final InventoryService inventoryService;
    private final CustomerRepository customerRepository;

    private TenantContext ctx() {
        return (TenantContext) SecurityContextHolder.getContext()
            .getAuthentication().getDetails();
    }
    
    private BigDecimal fetchAvgCost(UUID branchId, UUID productId) {
        return inventoryRepository
            .findByBusinessIdAndBranchIdAndProductId(
                ctx().getBusinessId(), branchId, productId)
            .map(Inventory::getAverageCost)
            .orElse(BigDecimal.ZERO);
    }

    public Page<SaleResponse> list(Pageable pageable) {
        return saleRepo.findByBusinessId(ctx().getBusinessId(), pageable)
            .map(this::toResponse);
    }

    public SaleResponse get(UUID id) {
        Sale sale = saleRepo.findByIdAndBusinessId(id, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Sale not found"));
        return toResponse(sale);
    }

    @Transactional
    @Auditable(entityType = "SALE", action = "CREATE")
    public SaleResponse create(CreateSaleRequest req) {
        UUID businessId = ctx().getBusinessId();
        Customer customer = null;

        if (req.customerId() != null) {

            customer = customerRepository
                    .findByIdAndBusinessId(
                            req.customerId(),
                            businessId)
                    .orElseThrow(() ->
                            AppException.notFound(
                                    "Customer not found"));

            if (!"ACTIVE".equals(customer.getStatus())) {

                throw AppException.conflict(
                        "Customer is inactive");
            }
        }
        String invoiceNumber = generateInvoiceNumber(businessId);

        BigDecimal subtotal = req.items().stream()
            .map(i -> i.unitPrice().multiply(i.quantity()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal discount = req.discount() != null ? req.discount() : BigDecimal.ZERO;
        BigDecimal tax = BigDecimal.ZERO;   // tax removed — no GST
        BigDecimal total = subtotal.subtract(discount).add(tax);

        Sale sale = Sale.builder()
            .id(UUID.randomUUID())
            .businessId(businessId)
            .branchId(req.branchId())
            .invoiceNumber(invoiceNumber)
            .customerId(req.customerId())
            .customerName(
                    customer != null
                            ? customer.getName()
                            : req.customerName()
            )
            .customerPhone(
                    customer != null
                            ? customer.getPhone()
                            : req.customerPhone()
            )
            .subtotal(subtotal)
            .discount(discount)
            .tax(tax)
            .total(total)
            .status("COMPLETED")
            .createdBy(ctx().getUserId())
            .createdAt(Instant.now())
            .updatedAt(Instant.now())
            .build();
        saleRepo.save(sale);

        for (SaleItemRequest item : req.items()) {
            BigDecimal lineTotal = item.unitPrice().multiply(item.quantity());
            BigDecimal unitCost = item.unitCost() != null ? item.unitCost() : fetchAvgCost(req.branchId(), item.productId());
            SaleItem si = SaleItem.builder()
                .id(UUID.randomUUID())
                .saleId(sale.getId())
                .productId(item.productId())
                .quantity(item.quantity())
                .unitPrice(item.unitPrice())
                .lineTotal(lineTotal)
                .unitCost(unitCost)
                .build();
            saleItemRepo.save(si);

            // Stock-out via InventoryService (FEFO)
            StockOutRequest stockOut = new StockOutRequest(
                UUID.randomUUID(),
                req.branchId(),
                item.productId(),
                item.quantity(),
                "Sale: " + invoiceNumber
            );
            inventoryService.stockOut(stockOut);
        }

        for (PaymentRequest pay : req.payments()) {
            Payment payment = Payment.builder()
                .id(UUID.randomUUID())
                .saleId(sale.getId())
                .method(pay.method())
                .status("COMPLETED")
                .amount(pay.amount())
                .gatewayReference(pay.gatewayReference())
                .createdAt(Instant.now())
                .build();
            paymentRepo.save(payment);
        }

        return toResponse(sale);
    }

    public SalesSummaryResponse summary() {
        List<Sale> sales = saleRepo.findByBusinessId(ctx().getBusinessId(), Pageable.unpaged()).getContent();
        long totalSales = sales.size();
        BigDecimal totalRevenue = sales.stream()
            .map(Sale::getTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalDiscount = sales.stream()
            .map(Sale::getDiscount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new SalesSummaryResponse(totalSales, totalRevenue, totalDiscount);
    }

    private String generateInvoiceNumber(UUID businessId) {
        return "INV-" + System.currentTimeMillis() % 100000;
    }

    private SaleResponse toResponse(Sale sale) {
        List<SaleItem> items = saleItemRepo.findBySaleId(sale.getId());
        List<Payment> payments = paymentRepo.findBySaleId(sale.getId());
        return new SaleResponse(
            sale.getId(), sale.getBranchId(), sale.getInvoiceNumber(),
            sale.getCustomerId(), sale.getCustomerName(), sale.getCustomerPhone(),
            sale.getSubtotal(), sale.getDiscount(), sale.getTax(), sale.getTotal(),
            sale.getStatus(),
            items.stream().map(i -> new SaleItemResponse(
                i.getId(), i.getProductId(), i.getQuantity(),
                i.getUnitPrice(), i.getLineTotal())).toList(),
            payments.stream().map(p -> new PaymentResponse(
                p.getId(), p.getMethod(), p.getStatus(),
                p.getAmount(), p.getGatewayReference())).toList()
        );
    }
}
