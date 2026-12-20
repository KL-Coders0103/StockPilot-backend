package com.stockpilot.batch.service;

import com.stockpilot.audit.annotation.Auditable;
import com.stockpilot.batch.dto.*;
import com.stockpilot.batch.entity.Batch;
import com.stockpilot.batch.repository.BatchRepository;
import com.stockpilot.common.exception.AppException;
import com.stockpilot.inventory.service.InventoryAccess;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
public class BatchService {

    private final BatchRepository batchRepository;
    private final InventoryAccess access;

    private void validateDates(LocalDate manufacturing,
                               LocalDate expiry) {

        if (manufacturing != null && expiry != null
                && expiry.isBefore(manufacturing)) {

            throw AppException.badRequest(
                    "Expiry date cannot precede manufacturing date"
            );
        }
    }

    private Batch find(UUID id, UUID businessId, UUID branchId) {

        return batchRepository
                .findByIdAndBusinessIdAndBranchId(
                        id, businessId, branchId)
                .orElseThrow(() ->
                        AppException.notFound("Batch not found"));
    }

    @Transactional(readOnly = true)
    public List<BatchResponse> list(UUID branchId, UUID productId) {

        UUID businessId =
                access.require(branchId, false, false)
                      .getBusinessId();

        List<Batch> batches = productId == null
                ? batchRepository.findByBusinessIdAndBranchId(
                        businessId, branchId)
                : batchRepository.findFefoBatches(
                        businessId, branchId, productId);

        return batches.stream()
                .map(BatchResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public BatchResponse get(UUID id, UUID branchId) {

        UUID businessId =
                access.require(branchId, false, false)
                      .getBusinessId();

        return BatchResponse.from(
                find(id, businessId, branchId)
        );
    }

    @Transactional
    @Auditable(entityType = "BATCH", action = "CREATE")
    public BatchResponse create(CreateBatchRequest request) {

        UUID businessId =
                access.require(request.branchId(), true, false)
                      .getBusinessId();

        access.validateProduct(
                businessId, request.productId());

        validateDates(
                request.manufacturingDate(),
                request.expiryDate()
        );

        String number = request.batchNumber().trim();

        if (batchRepository
                .existsByBusinessIdAndBranchIdAndProductIdAndBatchNumber(
                        businessId,
                        request.branchId(),
                        request.productId(),
                        number)) {

            throw AppException.conflict(
                    "Batch number already exists");
        }

        Instant now = Instant.now();

        Batch batch = Batch.builder()
                .id(UUID.randomUUID())
                .businessId(businessId)
                .branchId(request.branchId())
                .productId(request.productId())
                .batchNumber(number)
                .manufacturingDate(request.manufacturingDate())
                .expiryDate(request.expiryDate())
                .quantity(BigDecimal.ZERO)
                .reservedQuantity(BigDecimal.ZERO)
                .unitCost(BigDecimal.ZERO)
                .status("ACTIVE")
                .createdAt(now)
                .updatedAt(now)
                .build();

        return BatchResponse.from(
                batchRepository.save(batch)
        );
    }

    @Transactional
    @Auditable(entityType = "BATCH", action = "UPDATE")
    public BatchResponse update(
            UUID id,
            UUID branchId,
            UpdateBatchRequest request) {

        UUID businessId =
                access.require(branchId, true, true)
                      .getBusinessId();

        Batch batch = find(id, businessId, branchId);

        if (request.batchNumber() != null) {

            String number = request.batchNumber().trim();

            if (number.isBlank()) {
                throw AppException.badRequest(
                        "Batch number cannot be blank");
            }

            if (!number.equals(batch.getBatchNumber())
                    && batchRepository
                    .existsByBusinessIdAndBranchIdAndProductIdAndBatchNumber(
                            businessId, branchId,
                            batch.getProductId(), number)) {

                throw AppException.conflict(
                        "Batch number already exists");
            }

            batch.setBatchNumber(number);
        }

        if (request.manufacturingDate() != null) {
            batch.setManufacturingDate(
                    request.manufacturingDate());
        }

        if (request.expiryDate() != null) {
            batch.setExpiryDate(request.expiryDate());
        }

        validateDates(
                batch.getManufacturingDate(),
                batch.getExpiryDate()
        );

        batch.setUpdatedAt(Instant.now());

        return BatchResponse.from(
                batchRepository.save(batch)
        );
    }

    @Transactional
    @Auditable(entityType = "BATCH", action = "QUARANTINE")
    public BatchResponse quarantine(
            UUID id, UUID branchId) {

        UUID businessId =
                access.require(branchId, true, true)
                      .getBusinessId();

        Batch batch = find(id, businessId, branchId);

        batch.setStatus("QUARANTINED");
        batch.setUpdatedAt(Instant.now());

        return BatchResponse.from(
                batchRepository.save(batch)
        );
    }

    @Transactional
    @Auditable(entityType = "BATCH", action = "ACTIVATE")
    public BatchResponse activate(
            UUID id, UUID branchId) {

        UUID businessId =
                access.require(branchId, true, true)
                      .getBusinessId();

        Batch batch = find(id, businessId, branchId);

        batch.setStatus("ACTIVE");
        batch.setUpdatedAt(Instant.now());

        return BatchResponse.from(
                batchRepository.save(batch)
        );
    }

    @Transactional(readOnly = true)
    public List<BatchResponse> expiring(
            UUID branchId, int days) {

        if (days < 0 || days > 365) {
            throw AppException.badRequest("Invalid days");
        }

        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDate endDate = today.plusDays(days);

        return list(branchId, null).stream()
                .filter(b -> b.expiryDate() != null)
                .filter(b -> b.quantity().signum() > 0)
                .filter(b -> !b.expiryDate().isBefore(today))
                .filter(b -> !b.expiryDate().isAfter(endDate))
                .sorted(Comparator.comparing(
                        BatchResponse::expiryDate))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BatchResponse> expired(UUID branchId) {

        return list(branchId, null).stream()
                .filter(BatchResponse::expired)
                .filter(b -> b.quantity().signum() > 0)
                .toList();
    }
}