package com.tabzero.common.security;

import com.tabzero.common.error.ApiErrorResponse;
import com.tabzero.common.error.ErrorCode;
import com.tabzero.common.web.CorrelationIdFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.MediaType;
import tools.jackson.databind.ObjectMapper;

/** Writes an {@link ApiErrorResponse} to a raw servlet response (used by security filters). */
public final class ApiErrorWriter {

    private ApiErrorWriter() {
    }

    public static void write(
            ObjectMapper mapper,
            HttpServletRequest request,
            HttpServletResponse response,
            ErrorCode code,
            String message)
            throws IOException {
        response.setStatus(code.status().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ApiErrorResponse body = ApiErrorResponse.of(
                code, message, request.getRequestURI(), CorrelationIdFilter.current());
        mapper.writeValue(response.getWriter(), body);
    }
}
