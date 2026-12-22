package com.stockpilot.notification.dto;

import com.stockpilot.notification.entity.NotificationPreference;

import java.math.BigDecimal;

public record PreferencesResponse(

        boolean lowStockEnabled,

        boolean expiryEnabled,

        BigDecimal lowStockThreshold,

        int expiryDays

) {

    public static PreferencesResponse from(
            NotificationPreference preference) {

        return new PreferencesResponse(

                preference.isLowStockEnabled(),

                preference.isExpiryEnabled(),

                preference.getLowStockThreshold(),

                preference.getExpiryDays()
        );
    }
}