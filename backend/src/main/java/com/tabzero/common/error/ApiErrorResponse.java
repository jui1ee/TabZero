package com.tabzero.common.error;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.List;

/** Consistent error envelope returned for every mapped error. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String code,
        String message,
        String path,
        String correlationId,
        List<FieldError> fieldErrors) {

    public record FieldError(String field, String message) {
    }

    public static ApiErrorResponse of(
            ErrorCode code, String message, String path, String correlationId) {
        return new ApiErrorResponse(
                Instant.now(), code.status().value(), code.name(), message, path, correlationId, null);
    }

    public static ApiErrorResponse validation(
            String message, String path, String correlationId, List<FieldError> fieldErrors) {
        return new ApiErrorResponse(
                Instant.now(),
                ErrorCode.VALIDATION_FAILED.status().value(),
                ErrorCode.VALIDATION_FAILED.name(),
                message,
                path,
                correlationId,
                fieldErrors);
    }
}
