package com.africinvest.erp.exception.custom;

import com.africinvest.erp.exception.utility.ApiError;
import com.africinvest.erp.exception.utility.ResponseEntityBuilder;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * BaseException is the abstract parent class for all custom exceptions in the application.
 * <p>
 * It extends {@link RuntimeException} and provides a consistent way to handle exceptions
 * and build structured API error responses via {@link #handle(HttpStatus, String, Throwable, boolean)}.
 * <p>
 * Features:
 * <ul>
 *   <li>Holds a technical error message for logging purposes.</li>
 *   <li>Optionally captures a {@link Throwable} cause.</li>
 *   <li>Generates an {@link ApiError} response that can be sent to the frontend with
 *       a standard structure including timestamp, HTTP status, user-friendly message, and error details.</li>
 * </ul>
 *
 * <p>Usage example:</p>
 * <pre>{@code
 * // Throwing a custom exception
 * throw new AiServiceException("AI service unavailable", e);
 *
 * // Handling in an exception handler
 * @ExceptionHandler(AiServiceException.class)
 * public ResponseEntity<Object> handleAiServiceException(AiServiceException ex) {
 *     return ex.handle(HttpStatus.SERVICE_UNAVAILABLE, "AI Service Unavailable", ex.getMessage());
 * }
 * }</pre>
 */
@Slf4j
public abstract class BaseException extends RuntimeException {

    /**
     * Constructs a new BaseException with the specified detail message.
     *
     * @param message The technical error message for logging purposes.
     */
    public BaseException(String message) {
        super(message);
    }

    /**
     * Constructs a new BaseException with the specified detail message and cause.
     *
     * @param message The technical error message for logging purposes.
     * @param cause   The original exception that caused this exception.
     */
    public BaseException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * this is used only for DealNotFoundException until refactoring
     * DO NOT USE IT
     */
    @Deprecated
    public BaseException() {
        super();
    }
    /**
     * Builds a structured {@link ApiError} response wrapped in a {@link ResponseEntity}.
     * <p>
     * This method is intended to be called from an {@link org.springframework.web.bind.annotation.ExceptionHandler}
     * to standardize the error response sent to the frontend.
     *
     * @param status       The HTTP status to return to the client.
     * @param message      A user-friendly message that can be displayed in the frontend.
     * @param ex The Throwable error (for logging/debugging) to include in the error details.
     * @return A {@link ResponseEntity} containing the structured {@link ApiError}.
     */
    public ResponseEntity<Object> handle(
            @NotNull HttpStatus status,
            String message,
            @NotNull Throwable ex,
            boolean isDev) {

        log.error("Exception occurred: {}", ex.getMessage(), ex);
        List<String> details = new ArrayList<>();

        if (isDev) {
            details.add(ex.getMessage());
            if (ex.getCause() != null) {
                details.add(ex.getCause().toString());
            }
        } else {
            details.add("Please contact support.");
        }

        ApiError apiError = ApiError.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .message(message)
                .errors(details)
                .build();
        return ResponseEntityBuilder.build(apiError);
    }
}
