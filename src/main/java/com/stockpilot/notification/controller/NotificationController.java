package com.stockpilot.notification.controller;

import com.stockpilot.common.response.ApiResponse;

import com.stockpilot.notification.dto.*;
import com.stockpilot.notification.service.NotificationService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@PreAuthorize(
    "hasAnyRole('OWNER','MANAGER','INVENTORY_STAFF')"
)
public class NotificationController {

    private final NotificationService service;

    // LIST NOTIFICATIONS

    @GetMapping
    public ApiResponse<Page<NotificationResponse>> list(

            @RequestParam UUID branchId,

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "20") int size) {

        return ApiResponse.ok(
                service.list(branchId, page, size));
    }

    // GET NOTIFICATION DETAILS

    @GetMapping("/{id}")
    public ApiResponse<NotificationResponse> get(

            @PathVariable UUID id,

            @RequestParam UUID branchId) {

        return ApiResponse.ok(
                service.get(id, branchId));
    }

    // MARK AS READ

    @PatchMapping("/{id}/read")
    public ApiResponse<NotificationResponse> markRead(

            @PathVariable UUID id,

            @RequestParam UUID branchId) {

        return ApiResponse.ok(

                "Notification marked as read",

                service.markRead(id, branchId)
        );
    }

    // GET PREFERENCES

    @GetMapping("/preferences")
    public ApiResponse<PreferencesResponse>
            getPreferences() {

        return ApiResponse.ok(
                service.getPreferences());
    }

    // UPDATE PREFERENCES

    @PatchMapping("/preferences")
    public ApiResponse<PreferencesResponse>
            updatePreferences(

            @Valid
            @RequestBody PreferencesRequest request) {

        return ApiResponse.ok(

                "Notification preferences updated",

                service.updatePreferences(request)
        );
    }

    // REFRESH STOCK ALERTS

    @PostMapping("/refresh")
    public ApiResponse<List<NotificationResponse>> refresh(

            @RequestParam UUID branchId) {

        return ApiResponse.ok(

                "Notifications refreshed successfully",

                service.refresh(branchId)
        );
    }
}