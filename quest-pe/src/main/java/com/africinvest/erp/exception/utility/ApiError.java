package com.africinvest.erp.exception.utility;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * ApiError is a structured DTO used for returning error information
 * from the backend to the frontend in a standardized format.
 *
 * <p>It contains both a user-friendly message and an optional list of
 * technical details for debugging.</p>
 *
 * <p>Example JSON structure returned to the frontend:</p>
 * <pre>
 * {
 *   "status": 503,
 *   "timestamp": "2025-11-14T10:22:12",
 *   "message": "AI service temporarily unavailable. Please try again later.",
 *   "errors": [
 *     "AI API returned non-success: 401 Unauthorized"
 *   ]
 * }
 * </pre>
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ApiError {

    /**
     * The HTTP status code associated with the error (e.g., 404, 503).
     */
    private int status;

    /**
     * The timestamp when the error occurred.
     */
    private LocalDateTime timestamp;

    /**
     * A user-friendly error message intended to be displayed to the client.
     */
    private String message;

    /**
     * Optional technical details or stack traces intended for developer debugging.
     * Can be empty in production to avoid leaking sensitive information.
     */
    private List<String> errors;
}