package com.portfolio.finance.exception;

import java.time.Instant;
import java.util.List;

/**
 * Formato padrão de erro retornado pela API, usado pelo GlobalExceptionHandler.
 */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        List<FieldErrorDetail> fieldErrors
) {
    public record FieldErrorDetail(String field, String message) {
    }
}
