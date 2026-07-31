package com.africinvest.erp.exception.utility;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;


/**
 * ResponseEntityBuilder is a utility class for converting an {@link ApiError} into a
 * {@link ResponseEntity} with the corresponding HTTP status.
 *
 * <p>This ensures all error responses follow a consistent structure and status code mapping.</p>
 *
 * <p>Usage:</p>
 * <pre>{@code
 * ApiError apiError = ApiError.builder()
 *      .status(404)
 *      .message("Resource not found")
 *      .errors(List.of("Company with ID 123 does not exist"))
 *      .build();
 *
 * ResponseEntity<Object> response = ResponseEntityBuilder.build(apiError);
 * }</pre>
 */
public class ResponseEntityBuilder {

    /**
     * Builds a {@link ResponseEntity} containing the provided {@link ApiError}.
     *
     * @param apiError the ApiError object to be returned
     * @return ResponseEntity containing the ApiError and corresponding HTTP status
     */
    public static @NonNull ResponseEntity<Object> build(@NonNull final ApiError apiError){
        return new ResponseEntity<>(apiError, HttpStatus.valueOf(apiError.getStatus()));
    }
}