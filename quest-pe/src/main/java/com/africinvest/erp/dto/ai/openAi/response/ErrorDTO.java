package com.africinvest.erp.dto.ai.openAi.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Captures error details when the response generation fails.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorDTO {
    /** Human-readable error message. */
    private String message;

    /** Type of error (e.g., "invalid_request_error"). */
    private String type;

    /** Parameter that caused the error, if applicable. */
    private Object param;

    /** Error code, if available. */
    private Object code;
}