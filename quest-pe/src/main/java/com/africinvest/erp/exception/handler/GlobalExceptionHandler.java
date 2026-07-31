package com.africinvest.erp.exception.handler;

import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.custom.*;
import com.africinvest.erp.exception.utility.ApiError;
import com.africinvest.erp.exception.utility.ResponseEntityBuilder;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * GlobalExceptionHandler provides centralized exception handling across all controllers
 * in the application. It extends {@link ResponseEntityExceptionHandler} to handle common
 * Spring MVC exceptions and uses custom exception classes to standardize error responses.
 *
 *
 * <p>All error responses follow the {@link ApiError} structure:
 * <pre>
 * {
 *   "status": 400,
 *   "timestamp": "2025-11-14T10:22:12",
 *   "message": "User-friendly message",
 *   "errors": [
 *     "Technical or detailed message for debugging"
 *   ]
 * }
 * </pre>
 *
 * <p>Example usage:</p>
 * <pre>{@code
 * // Custom exception thrown in service
 * throw new AiServiceException("AI service temporarily unavailable", e);
 *
 * // Automatically handled by GlobalExceptionHandler
 * // Frontend receives structured ApiError
 * }</pre>
 *
 * <p>Order: HIGHEST_PRECEDENCE ensures this handler is invoked before other ControllerAdvice beans.</p>
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
@Slf4j
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    @Value("${app.dev.debug.mode:false}")
    private boolean isDev;

    @ExceptionHandler(RequiredFieldMissingException.class)
    public ResponseEntity<Object> handleRequiredFieldMissingException(RequiredFieldMissingException ex) {
        return ex.handle(HttpStatus.INTERNAL_SERVER_ERROR, "Required field is missing", ex, isDev);
    }

    @ExceptionHandler(DealSpecificationException.class)
    public ResponseEntity<Object> handleDealSpecificationException(DealSpecificationException ex) {
        return ex.handle(HttpStatus.INTERNAL_SERVER_ERROR, "Deal Service Error", ex, isDev);
    }

    @ExceptionHandler(DealNotFoundException.class)
    public ResponseEntity<Object> handleDealNotFoundException(DealNotFoundException ex) {
        return ex.handle(HttpStatus.NOT_FOUND, "Deal Not Found", ex, isDev);
    }

    @ExceptionHandler(CompanyNotFoundException.class)
    public ResponseEntity<Object> handleCompanyNotFoundException(CompanyNotFoundException ex) {
        return ex.handle(HttpStatus.NOT_FOUND, "Company Not Found", ex, isDev);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Object> handleUserNotFoundException(UserNotFoundException ex) {
        return ex.handle(HttpStatus.UNAUTHORIZED, "User Not Found", ex, isDev);
    }

    @ExceptionHandler(AiDocumentProcessingException.class)
    public ResponseEntity<Object> handleAiDocumentProcessingException(AiDocumentProcessingException ex) {
        return ex.handle(HttpStatus.BAD_REQUEST, "Failed To Process Document Into Ai Provider", ex, isDev);
    }

    @ExceptionHandler(FileConversionException.class)
    public ResponseEntity<Object> handleFileConversionException(FileConversionException ex) {
        return ex.handle(HttpStatus.BAD_REQUEST, "Failed To Convert File", ex, isDev);
    }

    @ExceptionHandler(UnsupportedFileTypeException.class)
    public ResponseEntity<Object> handleUnsupportedFileTypeException(UnsupportedFileTypeException ex) {
        return ex.handle(HttpStatus.BAD_REQUEST,"Unsupported Type.", ex, isDev);
    }

    @ExceptionHandler(AudioTranscriptionException.class)
    public ResponseEntity<Object> handleAudioTranscriptionException(AudioTranscriptionException ex) {
        return ex.handle(HttpStatus.BAD_REQUEST, "Failed To Transcribe AUdio.", ex, isDev);
    }

    @ExceptionHandler(ConversationNotFoundException.class)
    public ResponseEntity<Object> handleConversationNotFoundException(ConversationNotFoundException ex){
        return ex.handle(HttpStatus.NOT_FOUND, "Conversation Not Found", ex, isDev);
    }

    @ExceptionHandler(JsonExtractionException.class)
    public ResponseEntity<Object> handleJsonExtractionException(JsonExtractionException ex) {
        return ex.handle(HttpStatus.BAD_REQUEST,"Failed To Extract Json", ex,isDev);
    }

    @ExceptionHandler(JsonParsingException.class)
    public ResponseEntity<Object> handleJsonParsingException(JsonParsingException ex) {
        return ex.handle(HttpStatus.BAD_REQUEST,"Failed To Parse Json", ex, isDev);
    }

    @ExceptionHandler(JsonConversionException.class)
    public ResponseEntity<Object> handleJsonConversionException(JsonConversionException ex) {
        return ex.handle(HttpStatus.BAD_REQUEST,"Failed To Convert To Json", ex, isDev);
    }

    @ExceptionHandler(MetricsProcessingException.class)
    public ResponseEntity<Object> handleMetricsProcessingException(MetricsProcessingException ex) {
        return ex.handle(HttpStatus.BAD_REQUEST,"Failed To Process Metrics", ex, isDev);
    }
    /**
     * Handles {@link ResourceNotFoundException} and returns a 404 response.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Object> handleResourceNotFoundException(ResourceNotFoundException ex) {
        return ex.handle(HttpStatus.NOT_FOUND,"Resource Not Found.", ex, isDev);
    }


    /**
     * Handles {@link CompanyNameNotFoundException} and returns a 400 response.
     */
    @ExceptionHandler(CompanyNameNotFoundException.class)
    public ResponseEntity<Object> handleCompanyNameNotFoundException(CompanyNameNotFoundException ex) {
        return ex.handle(HttpStatus.NOT_FOUND,"Invalid Company Name", ex, isDev);
    }

    /**
     * Handles {@link AiBadResponseException} and returns a 400 response.
     */
    @ExceptionHandler(AiBadResponseException.class)
    public ResponseEntity<Object> handleAiBadResponseException(AiBadResponseException ex) {
        return ex.handle(HttpStatus.BAD_REQUEST, "Invalid AI Response", ex, isDev);
    }

    /**
     * Handles {@link AiServiceException} and returns a 503 response.
     */
    @ExceptionHandler(AiServiceException.class)
    public ResponseEntity<Object> handleAiServiceException(AiServiceException ex) {
        return ex.handle(HttpStatus.SERVICE_UNAVAILABLE, "AI Service Unavailable", ex, isDev);
    }

    /**
     * Handles {@link IllegalArgumentException} and returns a 400 response.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    protected ResponseEntity<Object> handleIllegalArgumentException(@NotNull IllegalArgumentException ex) {
        return handleException(HttpStatus.BAD_REQUEST, "Validation failed", ex, isDev);
    }
    @ExceptionHandler(JsonProcessingException.class)
    protected ResponseEntity<Object> handleJsonProcessingException(@NotNull JsonProcessingException ex) {
        return handleException(HttpStatus.BAD_REQUEST, "Failed To Parse Json", ex, isDev);
    }




    /**
     * Handles unreadable HTTP messages (e.g., malformed JSON).
     */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(@NotNull HttpMessageNotReadableException ex,
                                                                  @NotNull HttpHeaders headers,
                                                                  @NotNull HttpStatusCode status,
                                                                  @NotNull WebRequest request) {
        return handleException(HttpStatus.BAD_REQUEST, "Malformed JSON found.", ex, isDev);
    }

    /**
     * Handles unsupported media types.
     */
    @Override
    protected ResponseEntity<Object> handleHttpMediaTypeNotSupported(@NotNull HttpMediaTypeNotSupportedException ex,
                                                                     @NotNull HttpHeaders headers,
                                                                     @NotNull HttpStatusCode status,
                                                                     @NotNull WebRequest request) {
        return handleException(HttpStatus.BAD_REQUEST, "Unsupported Media Type", ex, isDev);
    }

    /**
     * Handles "no handler found" (404) errors.
     */
    @Override
    protected ResponseEntity<Object> handleNoHandlerFoundException(@NotNull NoHandlerFoundException ex,
                                                                   @NotNull HttpHeaders headers,
                                                                   @NotNull HttpStatusCode status,
                                                                   @NotNull WebRequest request) {
        return handleException(HttpStatus.NOT_FOUND, "Method not supported", ex, isDev);
    }

    /**
     * Handles method argument validation errors.
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(@NotNull MethodArgumentNotValidException ex,
                                                                  @NotNull HttpHeaders headers,
                                                                  @NotNull HttpStatusCode status,
                                                                  @NotNull WebRequest request) {
        return handleException(
                HttpStatus.BAD_REQUEST,
                "Validation Errors",
                ex,
                isDev
        );
    }

    /**
     * Handles unsupported HTTP request methods.
     */
    @Override
    protected ResponseEntity<Object> handleHttpRequestMethodNotSupported(@NotNull HttpRequestMethodNotSupportedException ex,
                                                                         @NotNull HttpHeaders headers,
                                                                         @NotNull HttpStatusCode status,
                                                                         @NotNull WebRequest request) {
        return handleException(HttpStatus.NOT_FOUND, "Method not supported", ex, isDev);
    }

    /**
     * Centralized helper method to create a structured {@link ApiError} response.
     *
     * @param status       The HTTP status to return.
     * @param message      The user-friendly message for the frontend.
     * @param ex The Throwable error for backend logging.
     * @return A {@link ResponseEntity} containing the structured {@link ApiError}.
     */
    private @NotNull ResponseEntity<Object> handleException(HttpStatusCode status, String message, Throwable ex, boolean isDev) {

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
