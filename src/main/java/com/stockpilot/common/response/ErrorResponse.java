package com.stockpilot.common.response;

import java.util.Map;

public record ErrorResponse(
    boolean success,
    String code,
    String message,
    Map<String, String> fieldErrors
) {
    public static ErrorResponse of(String code, String message) {
        return new ErrorResponse(false, code, message, null);
    }
    public static ErrorResponse of(String code, String message, Map<String, String> fieldErrors) {
        return new ErrorResponse(false, code, message, fieldErrors);
    }
}